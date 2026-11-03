package com.fjycxt.user.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.mapper.ArticleMapper;
import com.fjycxt.api.mapper.CommentMapper;
import com.fjycxt.api.mapper.SearchMapper;
import com.fjycxt.api.pojo.Do.ArticleDo;
import com.fjycxt.api.pojo.Do.CommentDo;
import com.fjycxt.api.pojo.Do.SearchDo;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.enums.LogRateEnum;
import com.fjycxt.common.enums.SearchEnum;
import com.fjycxt.common.enums.SmsEnum;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.user.mapper.*;
import com.fjycxt.user.pojo.Do.*;
import com.fjycxt.user.pojo.Dto.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.user.pojo.Vo.GetUserListVo;
import com.fjycxt.user.pojo.Vo.UserInfoByUsernameVo;
import com.fjycxt.user.pojo.Vo.UserInfoVo;
import com.fjycxt.user.service.UserService;
import com.fjycxt.common.utils.*;
import com.fjycxt.user.utils.PasswordLoginUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private PasswordLoginUtil passwordLoginUtil;

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserMapper userMapper;

    @Resource
    private SearchMapper searchMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ResetPasswordConfig resetPasswordConfig;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public Page<GetUserListVo> getUserList(PageParam pageParam, GetUserListDto dto) {
        // 创建分页对象
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId= (String) claims.get("id");
        String keyword = dto.getKeyword();
        if(pageParam == null){
            List<GetUserListVo> list= userMapper.getUserList(dto);
            Page<GetUserListVo> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        if (keyword != null && !keyword.isEmpty()) {
            List<String> keywords = searchMapper.getMySearchKeywords(userId, SearchEnum.USER.getMsg());
            if (!keywords.contains(keyword)) {
                SearchDo searchDo = new SearchDo();
                searchDo.setUserId(userId);
                searchDo.setKeyword(keyword);
                searchDo.setMenu(SearchEnum.USER.getMsg());
                searchMapper.insert(searchDo);
            }
        }
        // 获取分页数据
        return userMapper.getUserList(pageParam.build(), dto);
    }

    @Override
    public Page<GetUserListVo> getUserRecycleList(PageParam pageParam, GetUserListDto dto) {
        // 获取分页数据
        return userMapper.getUserRecycleList(pageParam.build(), dto);
    }

    @Override
    public Result<String> passwordLogin(PasswordLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + dto.getUsername();
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 2. 验证码验证
        if (!StringUtils.hasText(dto.getCaptcha()) || !StringUtils.hasText(dto.getCaptchaKey())) {
            return Result.error("请输入验证码");
        }

        String storedCaptcha = valueOperations.get("captcha:" + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return Result.error("验证码已过期");
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return Result.error("验证码错误");
        }
        stringRedisTemplate.delete("captcha:" + dto.getCaptchaKey());

        // 3. 查询用户
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, dto.getUsername()));
        if(user == null){
            return Result.error("用户不存在");
        }
        Long disable = user.getDisable();
        Long deleted = user.getDeleted();
        if (disable != 0 || deleted != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(dto.getUsername(), user);
        }

        // 5. 密码正确，清除错误计数
        passwordLoginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);
        UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + dto.getUsername() + "登录系统";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(),  userType.getTypeName(), "login", LogRateEnum.INFO.getRate());
        return Result.success(user.getName()+"，欢迎登录房价预测系统",jwtToken);
    }

    @Override
    public Result<String> simpleLogin(String username, String password) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + username;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 3. 查询用户
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, username));
        if(user == null){
            return Result.error("用户不存在");
        }
        Long disable = user.getDisable();
        Long deleted = user.getDeleted();
        if (disable != 0 || deleted != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(username, user);
        }

        // 5. 密码正确，清除错误计数
        passwordLoginUtil.clearLoginFailureCount(username);

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);
        UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + username + "登录系统";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(),  userType.getTypeName(), "login", LogRateEnum.INFO.getRate());
        return Result.success(user.getName()+"，欢迎登录房价预测系统",jwtToken);
    }

    @Override
    public void getLineCaptchaStream(HttpServletResponse response) {
        try {
            // 生成验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100,4,20);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey); // 在header中返回key
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key"); // 允许前端读取自定义header

            // 直接写入图片流
            lineCaptcha.write(response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成验证码失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public Result register(UserRegisterDto dto) {
        // 验证密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, dto.getUsername()));
        if (user != null) {
            return Result.error("用户名已存在");
        }
        Long userTypeDm = 1L;
        UserTypeDo userType= userTypeMapper.selectById(userTypeDm);
        user = new UserDo();
        Date now = new Date();
        BeanUtils.copyProperties(dto, user);
        String uuid = UUID.randomUUID().toString();
        user.setId(uuid);
        user.setUserTypeName(userType.getTypeName());
        user.setUsername(dto.getUsername());
        user.setName("用户"+DateUtils.dateTimeNow());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setSex(2L);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setUserTypeDm(userTypeDm);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + dto.getUsername() + "完成用户注册";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), userType.getTypeName(),"system", LogRateEnum.INFO.getRate());
        userMapper.insert(user);
        return Result.success("注册成功");
    }

    @Override
    public Result<String> logout(String token) {
        // 从Redis中删除token
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(token);
        }
        return Result.success("退出登录成功");
    }

    @Override
    public UserInfoVo getUserInfo() {
        // 从ThreadLocal中获取用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        UserDo user = userMapper.selectById(userId);
        UserInfoVo vo = new UserInfoVo();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public Result<String> updateUserInfo(UpdateInfoDto dto) {
        // 从ThreadLocal中获取用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        UserDo user = userMapper.selectById(userId);
        BeanUtils.copyProperties(dto, user);
        if (dto.getBirthday() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String birthdayStr = sdf.format(dto.getBirthday());
            user.setBirthday(birthdayStr);
        }
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        return Result.success("用户信息更新成功");
    }

    @Override
    public Result<String> deleteUserByAdmin(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserDo user = userMapper.selectById(id);
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        if (typeDm != 3) {
            return Result.error("您没有权限");
        }
        threadPoolTaskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+claims.get("username") + "彻底删除用户" + user.getUsername()+"["+id+"]";
            logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
            commentMapper.delete(new LambdaQueryWrapper<CommentDo>().eq(CommentDo::getUserId, id));
            articleMapper.delete(new LambdaQueryWrapper<ArticleDo>().eq(ArticleDo::getUserId, id));
            userMapper.deleteById(id);
        });
        return Result.success("删除用户成功");
    }

    @Override
    public Result<String> recoverUserByAdmin(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserDo user = userMapper.selectById(id);
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        if (typeDm != 3) {
            return Result.error("您没有权限");
        }
        articleMapper.update(new LambdaUpdateWrapper<ArticleDo>().eq(ArticleDo::getUserId, id).set(ArticleDo::getDeleted, 0L));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+claims.get("username") + "恢复用户" + user.getUsername()+"["+id+"]";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
        user.setDeleted(0L);
        userMapper.updateById(user);
        return Result.success("恢复用户成功");
    }

    @Override
    public Result<String> deleteUser(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserDo user = userMapper.selectById(id);
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        if (typeDm <=user.getUserTypeDm()) {
            return Result.error("您没有权限");
        }
        articleMapper.update(new LambdaUpdateWrapper<ArticleDo>().eq(ArticleDo::getUserId, id).set(ArticleDo::getDeleted, 1L));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+claims.get("username") + "删除用户" + user.getUsername()+"["+id+"]";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
        user.setDeleted(1L);
        userMapper.updateById(user);
        return Result.success("删除用户成功");
    }

    @Override
    public Result<String> deleteUsersByAdmin(List<String> ids) {
        // 权限校验
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(typeDm);
        if (typeDm != 3) {
            return Result.error("您没有权限");
        }
        // 批量查询用户（用于日志）
        List<UserDo> users = userMapper.selectBatchIds(ids);
        // 批量删除
        String usernameList = users.stream()
                .map(UserDo::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + claims.get("username") + "彻底删除用户" + usernameList + "[" + ids + "]";
        // 日志记录仍按单个用户写入（保持原逻辑，逐条）
        users.forEach(user -> logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate()));
        // 批量删除关联评论
        commentMapper.delete(new LambdaQueryWrapper<CommentDo>().in(CommentDo::getUserId, ids));
        // 批量删除关联文章
        articleMapper.delete(new LambdaQueryWrapper<ArticleDo>().in(ArticleDo::getUserId, ids));
        // 批量删除用户
        userMapper.deleteBatchIds(ids);
        return Result.success("删除用户成功，共删除 " + users.size() + " 个用户");
    }

    @Override
    public Result<String> recoverUsersByAdmin(List<String> ids) {
        // 权限校验
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(typeDm);
        if (typeDm != 3) {
            return Result.error("您没有权限");
        }
        // 批量查询用户
        List<UserDo> users = userMapper.selectBatchIds(ids);
        articleMapper.update(new LambdaUpdateWrapper<ArticleDo>().in(ArticleDo::getUserId, ids).set(ArticleDo::getDeleted, 0L));
        // 批量恢复（deleted = 0）
        userMapper.update(new LambdaUpdateWrapper<UserDo>().in(UserDo::getId, ids).set(UserDo::getDeleted, 0L));
        // 记录日志
        String usernameList = users.stream()
                .map(UserDo::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + claims.get("username") + "恢复用户" + usernameList + "[" + ids + "]";
        users.forEach(user -> logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate()));
        return Result.success("恢复用户成功，共恢复 " + users.size() + " 个用户");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> deleteUsers(List<String> ids) {
        // 权限校验（管理员只能删比自己级别低的用户）
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userTypeAdmin = userTypeMapper.selectById(typeDm);
        // 批量查询用户
        List<UserDo> users = userMapper.selectBatchIds(ids);
        // 逐个校验权限：不能删同级或更高级别
        List<UserDo> noPermissionList = users.stream()
                .filter(u -> typeDm <= u.getUserTypeDm())
                .collect(Collectors.toList());
        if (!noPermissionList.isEmpty()) {
            String noPermissionNames = noPermissionList.stream()
                    .map(UserDo::getUsername)
                    .collect(Collectors.joining("、"));
            return Result.error("您没有权限删除用户：[" + noPermissionNames + "]");
        }
        articleMapper.update(new LambdaUpdateWrapper<ArticleDo>().in(ArticleDo::getUserId, ids).set(ArticleDo::getDeleted, 1L));
        // 批量逻辑删除（deleted = 1）
        userMapper.update(new LambdaUpdateWrapper<UserDo>().in(UserDo::getId, ids).set(UserDo::getDeleted, 1L));
        // 记录日志
        String usernameList = users.stream()
                .map(UserDo::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName() + claims.get("username") + "删除用户" + usernameList + "[" + ids + "]";
        users.forEach(user -> logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userTypeAdmin.getTypeName(), "system", LogRateEnum.WARN.getRate()));
        return Result.success("删除用户成功，共删除 " + users.size() + " 个用户");
    }

    @Override
    public Result<String> updatePassword(UpdatePasswordDto dto, String token) {
        // 验证新密码是否一致
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的新密码不一致");
        }
        // 从token中解析用户名
        Map<String,Object> claims = ThreadLocalUtil.get();
        String username = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        // 查询用户
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserDo::getUsername, username);
        UserDo user = userMapper.selectOne(lambdaQueryWrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }
        // 验证旧密码
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }
        // 更新密码
        Date now = new Date();
        user.setPassword(BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt()));
        user.setUpdateTime(now);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" +"用户"+claims.get("username") + "修改密码";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), userType.getTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        // 密码修改成功后，使当前token失效
        stringRedisTemplate.delete(token);
        return Result.success("密码修改成功，请重新登录");
    }

    @Override
    public void updateAvatar(String avatarUrl) {
        Map<String,Object> map = ThreadLocalUtil.get();
        String id = (String) map.get("id");
        UserDo user = userMapper.selectById(id);
        user.setUserPic(avatarUrl);
        userMapper.updateById(user);
    }

    @Override
    public Result<String> addSystemAdmin(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId = (String) claims.get("id");
        String adminUserName = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm < 3) {
            return Result.error("您没有权限");
        }
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        UserDo user = userMapper.selectById(id);
        Long userTypeDm = 2L;
        UserTypeDo userType= userTypeMapper.selectById(userTypeDm);
        user.setUserTypeDm(userTypeDm);
        user.setUserTypeName(userType.getTypeName());
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+adminUserName + "设置用户" + user.getUsername() + "为系统管理员";
        logUtils.insertLog(adminId,adminUserName,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return Result.success("设置成功");
    }

    @Override
    public Result<String> removeSystemAdmin(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String adminId = (String) claims.get("id");
        String adminUserName = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("您没有权限");
        }
        UserDo user = userMapper.selectById(id);
        Long userTypeDm = 1L;
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDm);
        UserTypeDo userType= userTypeMapper.selectById(userTypeDm);
        user.setUserTypeDm(userTypeDm);
        user.setUserTypeName(userType.getTypeName());
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + userTypeAdmin.getTypeName()+claims.get("username") + "撤销" + user.getUsername() + "的系统管理员身份";
        logUtils.insertLog(adminId,adminUserName,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return Result.success("撤销成功");
    }

    @Override
    public Result<String> resetLoginFailure(String username) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id = (String) claims.get("id");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        String adminUsername = (String) claims.get("username");

        UserTypeDo userType = userTypeMapper.selectById(typeDm);
        if (typeDm < 2) {
            return Result.error("您没有权限");
        }

        // 检查用户是否存在
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserDo::getUsername, username);
        UserDo user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null) {
            return Result.error("用户不存在");
        }

        try {
            // 1. 重置用户名的锁定
            String usernameFailKey = "login:fail:" + username;
            String usernameLockKey = "login:lock:" + username;
            stringRedisTemplate.delete(usernameFailKey);
            stringRedisTemplate.delete(usernameLockKey);

            // 2. 如果用户有手机号，也重置手机号的锁定
            if (StringUtils.hasText(user.getPhone())) {
                String phoneFailKey = "login:fail:phone:" + user.getPhone();
                String phoneLockKey = "login:lock:" + user.getPhone();
                stringRedisTemplate.delete(phoneFailKey);
                stringRedisTemplate.delete(phoneLockKey);
            }

            // 记录操作日志
            String logStr = String.format("[%s]管理员 %s 重置了用户 %s 的登录失败次数（用户名和手机号）",
                    DateUtils.formatDateTime(new Date()), adminUsername, username);
            logUtils.insertLog(id, adminUsername, logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.WARN.getRate());
            return Result.success("已成功重置用户 " + username + " 的登录失败次数");
        } catch (Exception e) {
            return Result.error("重置用户登录失败次数失败");
        }
    }

    @Override
    public Result<String> addUser(AddUserDto dto) {
        try {
            Map<String, Object> claims = ThreadLocalUtil.get();
            String id= (String) claims.get("id");
            Integer typeDmAdmin = (Integer) claims.get("userTypeDm");
            String adminUsername = (String) claims.get("username");
            UserTypeDo userTypeAdmin= userTypeMapper.selectById(Long.valueOf(typeDmAdmin));
            Long userTypeDm = 1L;
            UserTypeDo userTypeUser= userTypeMapper.selectById(userTypeDm);
            if (typeDmAdmin < 2) {
                return Result.error("您没有权限");
            }
            LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(UserDo::getUsername, dto.getUsername());
            UserDo user = userMapper.selectOne(lambdaQueryWrapper);
            if (user != null) {
                return Result.error("用户已存在");
            }
            user = new UserDo();
            Date now = new Date();
            BeanUtils.copyProperties(dto, user);
            if(dto.getSex()==null){
                user.setSex(2L);
            }
            if (dto.getBirthday() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String birthdayStr = sdf.format(dto.getBirthday());
                user.setBirthday(birthdayStr);
            }
            user.setId(UUID.randomUUID().toString());
            user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
            user.setCreateTime(now);
            user.setUpdateTime(now);
            user.setUserTypeDm(userTypeDm);
            user.setUserTypeName(userTypeUser.getTypeName());
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]管理员 " + adminUsername + "添加用户 " + dto.getUsername();
            logUtils.insertLog(id,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.INFO.getRate());
            userMapper.insert(user);
            return Result.success("添加用户成功");
        }
        catch (Exception e) {
            e.printStackTrace();
            return Result.error("添加用户失败");
        }
    }

    @Override
    public Result<String> resetUserPassword(String username) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id= (String) claims.get("id");
        Integer typeDmAdmin = (Integer) claims.get("userTypeDm");
        String adminUsername = (String) claims.get("username");
        UserTypeDo userTypeAdmin= userTypeMapper.selectById(typeDmAdmin);
        if (typeDmAdmin<2){
            return Result.error("您没有权限");
        }
        String password = resetPasswordConfig.getContext();
//        String password = ResetPasswordEnum.PASSWORD.getMsg();
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserDo::getUsername, username);
        UserDo user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Date now = new Date();
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setUpdateTime(now);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]管理员 " + adminUsername + "重置了用户 " + username + " 的密码";
        logUtils.insertLog(id,adminUsername,logStr, userTypeAdmin.getTypeDm(), userTypeAdmin.getTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return Result.success("重置用户密码成功");
    }

    @Override
    public Result<String> disableUser(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        UserDo user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return Result.error("您没有权限");
        }
        user.setDisable(1L);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+admin.getUserTypeName() + admin.getUsername() + "禁用了用户 " + user.getUsername();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return Result.success("禁用用户成功");
    }

    @Override
    public Result<String> cancelDisableUser(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String AdminId= (String) claims.get("id");
        UserDo admin = userMapper.selectById(AdminId);
        UserDo user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return Result.error("您没有权限");
        }
        user.setDisable(0L);
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]"+admin.getUserTypeName() + admin.getUsername() + "取消禁用了用户 " + user.getUsername();
        logUtils.insertLog(AdminId,admin.getUsername(),logStr, admin.getUserTypeDm(), admin.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return Result.success("取消禁用用户成功");
    }

    @Override
    public Result<UserInfoByUsernameVo> getUserInfoByUsername(String username) {
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, username));
        UserInfoByUsernameVo userInfoByUsernameVo = new UserInfoByUsernameVo();
        BeanUtils.copyProperties(user, userInfoByUsernameVo);
        return Result.success(userInfoByUsernameVo);
    }

    @Override
    public Result<String> deleteByPassword(String password, String captcha, String captchaKey, String token) {
        // 从token中解析用户名
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username = (String) claims.get("username");
        Integer typeDmAdmin = (Integer) claims.get("userTypeDm");
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, username));
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (typeDmAdmin == 3) {
            return Result.error("您是超级管理员，不能注销账号！");
        }
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        String storedCaptcha = stringRedisTemplate.opsForValue().get("captcha:" + captchaKey);
        if (storedCaptcha == null) {
            return Result.error("验证码已过期");
        }
        if (!captcha.equalsIgnoreCase(storedCaptcha)) {
            return Result.error("验证码错误");
        }
        stringRedisTemplate.delete("captcha:" + captchaKey);
        threadPoolTaskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + "用户"+username + "注销账号";
            logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), user.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
            commentMapper.delete(new LambdaQueryWrapper<CommentDo>().eq(CommentDo::getUserId, user.getId()));
            articleMapper.delete(new LambdaQueryWrapper<ArticleDo>().eq(ArticleDo::getUserId, user.getId()));
            userMapper.deleteById(user.getId());
        });
        return Result.success("注销账户成功");
    }

    @Override
    public Result<String> deleteByPhone(String phone, String code, String token) {
        // 从token中解析用户名
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username = (String) claims.get("username");
        Integer typeDmAdmin = (Integer) claims.get("userTypeDm");
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, username));
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (typeDmAdmin == 3) {
            return Result.error("您是超级管理员，不能注销账号！");
        }
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + phone;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }
        if (!code.equals(storedCode)) {
            // 验证码错误，处理失败计数
            return Result.error("验证码错误");
        }
        stringRedisTemplate.delete(key);
        threadPoolTaskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + "用户"+username + "注销账号";
            logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(), user.getUserTypeName(),"system", LogRateEnum.WARN.getRate());
            commentMapper.delete(new LambdaQueryWrapper<CommentDo>().eq(CommentDo::getUserId, user.getId()));
            articleMapper.delete(new LambdaQueryWrapper<ArticleDo>().eq(ArticleDo::getUserId, user.getId()));
            userMapper.deleteById(user.getId());
        });
        return Result.success("注销账户成功");
    }
}

package com.fjycxt.controller.common;

import com.aliyun.oss.model.OSSObjectSummary;
import com.fjycxt.common.domain.Result;
import com.fjycxt.common.utils.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传", description = "文件上传")
public class FileUploadController {

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        // 上传文件
        String originalFilename= file.getOriginalFilename();
        // 防止文件名重复
        String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        // 上传到阿里云oss
        String url = AliOssUtil.uploadFile(fileName, file.getInputStream());
        //file.transferTo(new File("C:\\Users\\HJL\\Desktop\\imgs\\"+fileName));
        return Result.success(url);
    }

    @PostMapping("/uploadTwoWay")
    @Operation(summary = "上传文件(二)")
    public String uploadTwoWay(MultipartFile file) throws IOException {
        return AliOssUtil.upload(file);
    }

    @PostMapping("/uploads")
    @Operation(summary = "批量上传文件")
    public List<String> uploads(MultipartFile[] files) throws IOException {
        return AliOssUtil.uploads(files);
    }

    @PostMapping("deleteByObjectName")
    @Operation(summary = "根据objectName删除文件")
    public Result<String> deleteByObjectName(String objectName) {
        AliOssUtil.delete(objectName);
        return Result.success("删除成功");
    }

    @PostMapping("deleteByUrl")
    @Operation(summary = "根据url删除文件")
    public Result<String> deleteByUrl(String url) throws Exception {
        String objectName = new URI(url).getPath().substring(1);
//        String objectName = url.substring(url.lastIndexOf("/") + 1);
        AliOssUtil.delete(objectName);
        return Result.success("删除成功");
    }

    @PostMapping("/deletesByObjectNameList")
    @Operation(summary = "根据objectName删除多个文件")
    public Result<String> deletesByObjectNameList(@RequestBody List<String> objectNames) {
        AliOssUtil.deletes(objectNames);
        return Result.success("删除成功,共删除"+objectNames.size()+"个文件");
    }

    @PostMapping("/deletesByUrlList")
    @Operation(summary = "根据url删除多个文件")
    public Result<String> deletesByUrlList(@RequestBody List<String> urls) throws Exception {
        List<String> objectNames = new ArrayList<>();
        for (String url : urls) {
            objectNames.add(new URI(url).getPath().substring(1));
        }
        AliOssUtil.deletes(objectNames);
        return Result.success("删除成功,共删除" + objectNames.size() + "个文件");
    }

    @PostMapping("/deletesByUrlListTwoWay")
    @Operation(summary = "根据url删除多个文件")
    public Result<String> deletesByUrlListTwoWay(@RequestBody List<String> urls) {
        List<String> keys = urls.stream()
                .map(url -> {
                    try {
                        return new URI(url).getPath().substring(1);
                    } catch (URISyntaxException e) {
                        throw new RuntimeException("非法的URL: " + url, e);
                    }
                })
                .toList();
        AliOssUtil.deletes(keys);
        return Result.success("删除成功,共删除" + keys.size() + "个文件");
    }

    @PostMapping("filelist")
    @ResponseBody
    @Operation(summary = "查询oss上的所有文件")
    public List<OSSObjectSummary> list() throws Exception {
        return AliOssUtil.list();
    }

    @PostMapping("downloadByObjectName")
    @Operation(summary = "根据objectName下载oss上的文件")
    public void downloadByObjectName(String objectName, HttpServletResponse response) throws IOException {
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + objectName + "\"");
        response.setCharacterEncoding("UTF-8");
        try (InputStream is = AliOssUtil.exportOssFile(objectName);
             OutputStream os = response.getOutputStream()) {
            is.transferTo(os);
        }
    }

    @PostMapping("downloadByObjectNameTwoWay")
    @Operation(summary = "根据objectName下载oss上的文件")
    public ResponseEntity<InputStreamResource> downloadByObjectNameTwoWay(String objectName) throws IOException {
        InputStream is = AliOssUtil.exportOssFile(objectName);
        ContentDisposition cd = ContentDisposition.attachment()
                .filename(objectName, StandardCharsets.UTF_8)
                .build();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(cd);
        return new ResponseEntity<>(new InputStreamResource(is), headers, HttpStatus.OK);
    }

    @PostMapping("downloadByUrl")
    @Operation(summary = "根据url下载oss上的文件")
    public void downloadByUrl(String url, HttpServletResponse response) throws IOException, URISyntaxException {
        String objectName = new URI(url).getPath().substring(1);
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + objectName + "\"");
        response.setCharacterEncoding("UTF-8");
        try (InputStream is = AliOssUtil.exportOssFile(objectName);
             OutputStream os = response.getOutputStream()) {
            is.transferTo(os);
        }
    }

    @PostMapping("downloadByUrlTwoWay")
    @Operation(summary = "根据url下载oss上的文件")
    public ResponseEntity<InputStreamResource> downloadByUrlTwoWay(String url) throws URISyntaxException {
        String objectName = new URI(url).getPath().substring(1);
        InputStream is = AliOssUtil.exportOssFile(objectName);
        ContentDisposition cd = ContentDisposition.attachment()
                .filename(objectName, StandardCharsets.UTF_8)
                .build();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(cd);
        return new ResponseEntity<>(new InputStreamResource(is), headers, HttpStatus.OK);
    }
}

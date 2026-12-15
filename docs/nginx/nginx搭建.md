# 启用https

---

## 一、准备目录结构

```bash
mkdir -p /usr/local/nginx/conf
mkdir -p /usr/local/nginx/cert
mkdir -p /usr/local/nginx/html/fjycxt
mkdir -p /usr/local/nginx/log
```

---

## 二、准备 nginx.conf 主配置

```bash
docker run --rm nginx cat /etc/nginx/nginx.conf > /usr/local/nginx/conf/nginx.conf
```

确认是**文件**，不是目录：

```bash
ls -l /usr/local/nginx/conf/nginx.conf
```

> 如果这条命令执行后 `nginx.conf` 变成了目录，说明挂载时 Docker 自动建了目录，需要先 `rm -rf /usr/local/nginx/conf/nginx.conf` 再重新生成。

---

## 三、准备 default.conf 站点配置

```bash
vi /usr/local/nginx/conf/default.conf
```

内容（**HTTPS 方案**，下面两段一起写）：

```nginx
# HTTP 跳 HTTPS
server {
    listen 80;
    server_name localhost;
    return 301 https://$host$request_uri;
}

# HTTPS 主站
server {
    listen 443 ssl;
    server_name localhost;

    ssl_certificate     /etc/nginx/cert/local.crt;
    ssl_certificate_key /etc/nginx/cert/local.key;

    location / {
        root   /usr/share/nginx/html/fjycxt;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass https://172.20.10.7:8083/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

> 如果只想用 HTTP，不要用这段，改用本文末尾「启用http」部分的配置。
>
> 注意：**不要**把 HTTP 静态服务和 HTTP 跳 HTTPS 两段 `listen 80` 同时写进同一个文件，会冲突，Nginx 只命中一个并给出 `conflicting server name` 警告。

---

## 四、放证书

把前端项目的证书拷过来：

```bash
cp /你的前端项目路径/certs/local.crt /usr/local/nginx/cert/
cp /你的前端项目路径/certs/local.key /usr/local/nginx/cert/
```

---

## 五、放前端打包产物

```bash
# 拷贝 dist 内容到 html 根目录（注意 dist/. 的写法）
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/fjycxt/
```

---

## 六、拉取 nginx 镜像

```bash
docker pull nginx
```

---

## 七、启动容器

```bash
docker rm -f fjycxtNginx 2>/dev/null

docker run -d --restart=always --name fjycxtNginx \
-p 9999:443 -p 9998:80 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/default.conf:/etc/nginx/conf.d/default.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

说明：
- `-p 9999:443`：HTTPS 访问端口
- `-p 9998:80`：HTTP 访问端口，会自动跳转到 HTTPS（不需要可删掉）
- `-v /usr/local/nginx/html:/usr/share/nginx/html`：挂载整个 html 目录，容器内 `/usr/share/nginx/html/fjycxt` 对应宿主机 `/usr/local/nginx/html/fjycxt`，与 `root /usr/share/nginx/html/fjycxt;` 一致
- `nginx.conf` 和 `default.conf` 分别挂载，`:ro` 只读，覆盖容器默认配置
- 去掉了 `--privileged=true`，Nginx 不需要特权模式

---

## 八、验证

```bash
# 1. 容器在跑
docker ps | grep fjycxtNginx

# 2. 配置语法正确
docker exec -it fjycxtNginx nginx -t

# 3. 容器内能看到前端文件
docker exec -it fjycxtNginx ls /usr/share/nginx/html/fjycxt

# 4. 容器内能读到证书
docker exec -it fjycxtNginx ls /etc/nginx/cert
```

访问：

- HTTPS：`https://172.20.10.7:9999/`
- HTTP 会自动跳到 HTTPS：`http://172.20.10.7:9998/`

浏览器提示自签证书不受信任，点“高级” → “继续前往”即可。

---

## 九、更新前端（以后每次重新打包后）

```bash
rm -rf /usr/local/nginx/html/fjycxt/*
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/fjycxt/
```

不用重启容器，挂载是实时的，刷新页面即可。

---

## 十、常用排查命令

```bash
docker logs fjycxtNginx                              # 看容器日志
docker exec -it fjycxtNginx cat /var/log/nginx/error.log   # 看 Nginx 错误日志
docker exec -it fjycxtNginx nginx -s reload          # 改完配置后重载
tail -f /usr/local/nginx/log/error.log               # 宿主机看错误日志
```

---

## 关键点回顾

| 坑                | 原因                                         | 解决                                                         |
| ----------------- | -------------------------------------------- | ------------------------------------------------------------ |
| `not a directory` | 挂载源被 Docker 自动建成目录                 | 先手动创建 `nginx.conf` 文件                                 |
| 403 Forbidden     | `index.html` 在 `dist/` 里，不在 html 根目录 | `cp -a dist/. html/`                                         |
| 刷新 404          | 缺 `try_files`                               | `try_files $uri $uri/ /index.html;`                          |
| 接口拿不到        | 反代写成 http，IP/端口不对                   | 用 `https://172.20.10.7:8083/` + `proxy_ssl_verify off;`     |
| HTTPS 起不来      | 证书没放或路径不对                           | 证书放到 `/usr/local/nginx/cert/`，配置里路径对应            |
| 镜像 tag 大写报错 | Docker 要求全小写                            | 用 `fjycxt` 这类全小写名                                     |
| 80 端口冲突       | 两段 `listen 80` 同时写                      | 只保留一种：HTTP 静态 或 跳 HTTPS，二选一                    |
| 多一层目录        | 挂载写成 `html/fjycxt:/usr/share/nginx/html/` | 挂载整个 `html` 目录：`-v /usr/local/nginx/html:/usr/share/nginx/html` |

---

按这个流程走，从零到 HTTPS 跑通一遍就能复现。以后只需要重复第五步和第九步来更新前端。



# 启用http

改回 HTTP 很简单，**只改 `default.conf`，不用动证书**（证书留着，以后想切回 HTTPS 还能用）。

---

## 一、改 `default.conf`

```bash
vi /usr/local/nginx/conf/default.conf
```

内容换成：

```nginx
server {
    listen       80;
    server_name  localhost;

    location / {
        root   /usr/share/nginx/html/fjycxt;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass https://172.20.10.7:8083/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

注意：
- 只保留一个 `listen 80` 的 server 块。
- **不要**留 `listen 443 ssl` 和 `return 301`，否则会冲突或强制跳转。
- `/api` 反代后端是 HTTPS，所以这里还是 `https://` + `proxy_ssl_verify off;`，这跟前端是 HTTP 不冲突。

---

## 二、重建容器（端口映射改回 80）

因为你之前映射的是 `-p 9999:443`，现在 Nginx 监听的是 80，所以要改映射：

```bash
docker rm -f fjycxtNginx

docker run -d --restart=always --name fjycxtNginx -p 9999:80 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/default.conf:/etc/nginx/conf.d/default.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

> 只映射 `9999:80`，因为现在只监听 80。

---

## 三、验证

```bash
docker ps | grep fjycxtNginx
docker exec -it fjycxtNginx nginx -t
docker exec -it fjycxtNginx ls /usr/share/nginx/html/fjycxt
```

访问 `http://172.20.10.7:9999/`。

---

## 如果不想重建容器

你之前如果映射的是 `-p 9999:443`，那容器内 80 端口没被映射出来，外部访问不到。所以**必须重建容器**把映射改成 `9999:80`。

如果你当初两个端口都映射了（`-p 9999:443 -p 9998:80`），那不用重建，只改 `default.conf`，然后：

```bash
docker exec -it fjycxtNginx nginx -t
docker exec -it fjycxtNginx nginx -s reload
```

访问 `http://172.20.10.7:9998/` 就行。

---

## 总结

| 项目           | HTTPS 时                         | 改回 HTTP                      |
| -------------- | -------------------------------- | ------------------------------ |
| `default.conf` | 两个 server（80 跳转 + 443 ssl） | 一个 server（listen 80）       |
| 容器映射       | `-p 9999:443`                    | `-p 9999:80`                   |
| 访问           | `https://172.20.10.7:9999/`      | `http://172.20.10.7:9999/`     |
| 证书           | 需要                             | 可以留着，不影响               |

改完 `default.conf`，重建容器，访问 `http://172.20.10.7:9999/` 就回到 HTTP 了。
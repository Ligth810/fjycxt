自签名证书（由 Self-Signed Cert Generator 签发）
====================================================
主题: CN=local
签发者: C=CN,OU=IT,O=SelfSigned,CN=SelfSigned Root CA
SAN: 172.20.10.7
有效期至: Wed Oct 08 22:41:09 CST 2036

文件说明：
  local.crt : 服务器证书（PEM）
  local.key : 服务器私钥（PEM，请妥善保管）
  ca-cert.pem              : 根 CA 证书（导入到客户端/系统信任区后访问 HTTPS 不再告警）

注意：证书过期后将无法使用 HTTPS，请及时续期（用同一 CA 重新签发即可，无需重新信任 CA）。

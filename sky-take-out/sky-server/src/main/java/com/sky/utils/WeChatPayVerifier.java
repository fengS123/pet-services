package com.sky.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.properties.WeChatProperties;
import com.wechat.pay.contrib.apache.httpclient.util.AesUtil;
import com.wechat.pay.contrib.apache.httpclient.util.PemUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.Base64;

/**
 * 微信支付 API v3 回调通知验证器。
 * <p>
 * 1. 校验 Wechatpay-Timestamp 与当前时间差不超过 5 分钟，防止历史通知重放；
 * 2. 校验 Wechatpay-Serial 与平台证书序列号一致；
 * 3. 用平台证书公钥验证 SHA256withRSA 签名，签名串为 timestamp\nnonce\nbody\n；
 * 4. 用 APIv3 密钥对 resource 做 AES-256-GCM 解密，得到交易 JSON。
 */
@Component
@Slf4j
public class WeChatPayVerifier {

    private static final long MAX_CLOCK_SKEW_SECONDS = 300L;

    @Autowired
    private WeChatProperties weChatProperties;

    /**
     * 验签并解密，返回微信交易对象（包含 out_trade_no、transaction_id、trade_state、amount 等）。
     *
     * @throws SecurityException 验签失败、通知过期或数据格式异常
     */
    public JSONObject verifyAndDecrypt(String body, String timestamp, String nonce, String signature, String serial) {
        if (isBlank(body) || isBlank(timestamp) || isBlank(nonce) || isBlank(signature) || isBlank(serial)) {
            throw new SecurityException("微信支付回调缺少签名头");
        }
        String apiV3Key = weChatProperties.getApiV3Key();
        String certPath = weChatProperties.getWeChatPayCertFilePath();
        if (isBlank(apiV3Key) || isBlank(certPath)) {
            throw new SecurityException("微信支付平台证书或APIv3密钥未配置");
        }

        long timestampSeconds;
        try {
            timestampSeconds = Long.parseLong(timestamp.trim());
        } catch (NumberFormatException e) {
            throw new SecurityException("微信支付回调时间戳非法", e);
        }
        long nowSeconds = System.currentTimeMillis() / 1000L;
        if (Math.abs(nowSeconds - timestampSeconds) > MAX_CLOCK_SKEW_SECONDS) {
            throw new SecurityException("微信支付回调时间戳已过期");
        }

        verifySignature(body, timestamp, nonce, signature, serial, certPath);

        try {
            JSONObject envelope = JSON.parseObject(body);
            if (envelope == null) {
                throw new SecurityException("微信支付回调报文为空");
            }
            JSONObject resource = envelope.getJSONObject("resource");
            if (resource == null) {
                throw new SecurityException("微信支付回调缺少resource");
            }
            String algorithm = resource.getString("algorithm");
            if (algorithm != null && !"AEAD_AES_256_GCM".equals(algorithm)) {
                throw new SecurityException("不支持的微信支付回调加密算法");
            }
            String ciphertext = resource.getString("ciphertext");
            String resourceNonce = resource.getString("nonce");
            String associatedData = resource.getString("associated_data");
            if (isBlank(ciphertext) || isBlank(resourceNonce)) {
                throw new SecurityException("微信支付回调加密数据不完整");
            }
            byte[] aadBytes = associatedData == null ? new byte[0] : associatedData.getBytes(StandardCharsets.UTF_8);
            String plaintext = new AesUtil(apiV3Key.getBytes(StandardCharsets.UTF_8))
                    .decryptToString(aadBytes, resourceNonce.getBytes(StandardCharsets.UTF_8), ciphertext);
            JSONObject transaction = JSON.parseObject(plaintext);
            if (transaction == null) {
                throw new SecurityException("微信支付回调解密结果为空");
            }
            return transaction;
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("微信支付回调解密失败", e);
        }
    }

    private void verifySignature(String body, String timestamp, String nonce, String signature,
                                 String serial, String certPath) {
        try (InputStream in = new FileInputStream(new File(certPath))) {
            X509Certificate certificate = PemUtil.loadCertificate(in);
            String expectedSerial = certificate.getSerialNumber().toString(16);
            if (!expectedSerial.equalsIgnoreCase(serial.trim())) {
                throw new SecurityException("微信支付平台证书序列号不匹配");
            }
            String message = timestamp.trim() + "\n" + nonce.trim() + "\n" + body + "\n";
            Signature signer = Signature.getInstance("SHA256withRSA");
            signer.initVerify(certificate.getPublicKey());
            signer.update(message.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes;
            try {
                signatureBytes = Base64.getDecoder().decode(signature.trim());
            } catch (IllegalArgumentException e) {
                throw new SecurityException("微信支付回调签名不是合法的Base64", e);
            }
            if (!signer.verify(signatureBytes)) {
                throw new SecurityException("微信支付回调签名校验失败");
            }
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("微信支付回调验签失败", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

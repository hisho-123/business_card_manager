package com.business_card_manager.backend.infrastructure.email

import com.business_card_manager.backend.domain.service.EmailService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.ses.SesClient
import software.amazon.awssdk.services.ses.model.*

@Service
class SesEmailService(
    private val sesClient: SesClient,
    @Value("\${aws.ses.from-email}") private val fromEmail: String
) : EmailService {

    override fun sendRegistrationEmail(toEmail: String, verificationLink: String) {
        val subject = "【名刺管理】メールアドレスの確認"
        val bodyText = """
            名刺管理アプリへのご登録ありがとうございます。
            
            以下のリンクをタップして、パスワードを登録してください。
            リンクの有効期限は24時間です。
            
            $verificationLink
            
            このメールに心当たりがない場合は、無視してください。
        """.trimIndent()

        val bodyHtml = """
            <!DOCTYPE html>
            <html lang="ja">
            <body style="font-family: sans-serif; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
              <h2 style="color: #4A90E2;">名刺管理アプリ - メールアドレスの確認</h2>
              <p>名刺管理アプリへのご登録ありがとうございます。</p>
              <p>以下のボタンをタップして、パスワードを登録してください。<br>
                 リンクの有効期限は<strong>24時間</strong>です。</p>
              <p style="text-align: center; margin: 30px 0;">
                <a href="$verificationLink"
                   style="background-color: #4A90E2; color: #fff; padding: 12px 24px;
                          text-decoration: none; border-radius: 4px; display: inline-block;">
                  パスワードを登録する
                </a>
              </p>
              <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
              <p style="font-size: 12px; color: #999;">
                このメールに心当たりがない場合は、無視してください。
              </p>
            </body>
            </html>
        """.trimIndent()

        val request = SendEmailRequest.builder()
            .source(fromEmail)
            .destination(
                Destination.builder()
                    .toAddresses(toEmail)
                    .build()
            )
            .message(
                Message.builder()
                    .subject(
                        Content.builder()
                            .data(subject)
                            .charset("UTF-8")
                            .build()
                    )
                    .body(
                        Body.builder()
                            .text(
                                Content.builder()
                                    .data(bodyText)
                                    .charset("UTF-8")
                                    .build()
                            )
                            .html(
                                Content.builder()
                                    .data(bodyHtml)
                                    .charset("UTF-8")
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        sesClient.sendEmail(request)
    }
}

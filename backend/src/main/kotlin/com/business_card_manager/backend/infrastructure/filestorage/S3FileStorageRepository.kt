package com.business_card_manager.backend.infrastructure.filestorage

import com.business_card_manager.backend.domain.repository.FileStorageRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest

@Component
class S3FileStorageRepository(
    private val s3Client: S3Client,
    @Value("\${aws.s3.bucket-name}") private val bucketName: String,
    @Value("\${aws.s3.endpoint}") private val endpoint: String,
    @Value("\${aws.s3.region}") private val region: String
) : FileStorageRepository {

    override fun upload(fileName: String, content: ByteArray, contentType: String): String {
        val putObjectRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(fileName)
            .contentType(contentType)
            .build()

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(content))
        return fileName
    }

    override fun generateUrl(filePath: String): String {
        // ローカル環境（LocalStack等）の場合はパススタイルURLを組み立てる
        return if (endpoint.contains("localhost") || endpoint.contains("127.0.0.1") || endpoint.contains("localstack")) {
            val sanitizedEndpoint = endpoint.removeSuffix("/")
            "$sanitizedEndpoint/$bucketName/$filePath"
        } else {
            // 本番AWS S3用 (仮想ホストスタイル)
            "https://$bucketName.s3.$region.amazonaws.com/$filePath"
        }
    }

    override fun delete(filePath: String) {
        val deleteObjectRequest = DeleteObjectRequest.builder()
            .bucket(bucketName)
            .key(filePath)
            .build()

        s3Client.deleteObject(deleteObjectRequest)
    }
}

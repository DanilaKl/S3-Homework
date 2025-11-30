package homework.filechange.service;

import homework.filechange.config.S3Properties;
import homework.filechange.dto.FileIdDto;
import homework.filechange.dto.FileInfoDto;
import homework.filechange.dto.FileListDto;
import homework.filechange.dto.ShareLinkResponseDto;
import homework.filechange.dto.UserStatisticsDto;
import homework.filechange.repository.S3Repository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class FileService {

    private static final String META_KEY_OWNER = "owner";
    private static final String META_KEY_FILENAME = "original-filename";

    private final S3Repository repository;
    private final String prefix;

    public FileService(S3Repository repository, S3Properties properties) {
        this.repository = repository;
        this.prefix = properties.getPrefix();
    }

    public FileIdDto uploadFile(String userId, MultipartFile file) {
        String fileId = UUID.randomUUID().toString();

        Map<String, String> metadata = new HashMap<>();
        metadata.put(META_KEY_OWNER, userId);
        metadata.put(META_KEY_FILENAME,
                file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename());

        try {
            repository.upload(
                    generateContentKey(userId, fileId),
                    file.getBytes(),
                    file.getContentType() == null ? "application/octet-stream" : file.getContentType(),
                    metadata
            );
        } catch (IOException e) {
            log.error("Failed to get file {} size: ", file.getOriginalFilename(), e);
            throw new RuntimeException(e);
        }

        return new FileIdDto(fileId);
    }

    public FileListDto listFiles(String userId) {
        List<String> fileNames = repository.list(generateUserKey(userId)).stream()
                .map(S3Object::key)
                .toList();

        return new FileListDto(fileNames);
    }

    public FileInfoDto getFileInfo(String userId, String fileId) {
        HeadObjectResponse response = repository.info(generateContentKey(userId, fileId));
        Map<String, String> metadata = response.metadata();

        return new FileInfoDto(metadata.get(META_KEY_OWNER),
                metadata.get(META_KEY_FILENAME),
                response.contentType(),
                response.contentLength());
    }

    public FileIdDto deleteFile(String userId, String fileId) {
        repository.delete(generateContentKey(userId, fileId));

        return new FileIdDto(fileId);
    }

    public ShareLinkResponseDto shareFile(String userId, String fileId, Duration ttl) {
        URL link = repository.generatePresignedUrl(generateContentKey(userId, fileId), ttl);

        return new ShareLinkResponseDto(link);
    }

    public UserStatisticsDto getUserFilesStatistics(String userKey) {
        List<S3Object> files = repository.list(generateUserKey(userKey));

        long occupiedSpace = 0;
        for (var file: files) {
            occupiedSpace += file.size();
        }

        return new UserStatisticsDto(files.size(), occupiedSpace);
    }

    private String generateUserKey(String userId) {
        return String.format("%s/%s", prefix, userId);
    }

    private String generateContentKey(String userId, String fileId) {
        return String.format("%s/%s", generateUserKey(userId), fileId);
    }
}

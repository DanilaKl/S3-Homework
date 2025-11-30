package homework.filechange.controller;

import homework.filechange.dto.FileIdDto;
import homework.filechange.dto.FileInfoDto;
import homework.filechange.dto.FileListDto;
import homework.filechange.dto.ShareLinkRequestDto;
import homework.filechange.dto.ShareLinkResponseDto;
import homework.filechange.service.FileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public FileIdDto uploadFile(@RequestParam("file") MultipartFile file, Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.uploadFile(apiKey, file);
    }

    @GetMapping
    public FileListDto listFiles(Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.listFiles(apiKey);
    }

    @GetMapping("/{file_id}")
    public FileInfoDto getFileInfo(@PathVariable("file_id") String fileId, Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.getFileInfo(apiKey, fileId);
    }

    @PostMapping("/{file_id}/share")
    public ShareLinkResponseDto createShareLink(@PathVariable("file_id") String fileId,
                                                @RequestBody ShareLinkRequestDto requestDto,
                                                Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.shareFile(apiKey, fileId, Duration.ofSeconds(requestDto.expiresIn()));
    }

    @DeleteMapping("/{file_id}")
    public FileIdDto deleteFile(@PathVariable("file_id") String fileId, Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.deleteFile(apiKey, fileId);
    }
}

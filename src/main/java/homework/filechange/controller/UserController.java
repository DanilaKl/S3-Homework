package homework.filechange.controller;

import homework.filechange.dto.UserStatisticsDto;
import homework.filechange.service.FileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final FileService fileService;

    public UserController(FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/stats")
    public UserStatisticsDto getUserStatistics(Authentication auth) {
        String apiKey = (String) auth.getPrincipal();

        return fileService.getUserFilesStatistics(apiKey);
    }
}

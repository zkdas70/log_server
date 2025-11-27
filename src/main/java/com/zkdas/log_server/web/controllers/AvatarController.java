package com.zkdas.log_server.web.controllers;

import com.zkdas.log_server.database.entity.user.CustomUserDetails;
import com.zkdas.log_server.web.service.CustomUserDetailsService;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.UUID;

// захотел сделать через рест контролер
@Slf4j
@RestController
@RequestMapping("/api/avatar")
public class AvatarController {
    // Константа для имени корневого каталога.
    private static final String AVATAR_DIRECTORY_NAME = "avatars";

    // Поле для хранения пути к корневому каталогу.
    // В данном примере используется домашняя директория пользователя.
    // В продакшен-среде следует использовать абсолютный путь,
    // который указан в application.properties.
    private final Path _ROOT_LOCATION = Paths.get(System.getProperty("user.home"), AVATAR_DIRECTORY_NAME);

    private final CustomUserDetailsService _USER_DETAILS_SERVICE;

    public AvatarController(CustomUserDetailsService userDetailsService) {
        this._USER_DETAILS_SERVICE = userDetailsService;
    }

    /**
     * Комментарий: Инициализация корневого каталога для хранения.
     */
    @PostConstruct
    public void init() {
        try {
            // Комментарий: Создаются все необходимые каталоги, если они не существуют.
            Files.createDirectories(this._ROOT_LOCATION);
        } catch (IOException e) {
            // Комментарий: Выбрасывается исключение, если не удалось инициализировать хранилище.
            throw new RuntimeException("Не удалось инициализировать каталог для аватаров!", e);
        }
    }

    /**
     * Комментарий: Обработчик для загрузки файла аватара.
     * @param avatar_file загружаемый файл
     * @return статус операции и ссылка на сохраненный файл
     */
    @PostMapping
    public ResponseEntity<Resource> upload_avatar(@AuthenticationPrincipal CustomUserDetails user,
                                                  @RequestParam("avatar_file") MultipartFile avatar_file) {

        // был ли передан файл.
        if (avatar_file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        try {
            // удаление старого файла
            var old_avatar_path = user.user_entity().avatar_path();
            if (old_avatar_path != null) {
                Path old_file_path = Paths.get(old_avatar_path);
                Files.deleteIfExists(old_file_path); // ошибка удаления выкенит из try
            }

            //Извлечение оригинального имени файла для определения расширения.
            String original_file_name = avatar_file.getOriginalFilename();
            String file_extension = "";

            int dot_index = Objects.requireNonNull(original_file_name).lastIndexOf('.');
            if (dot_index > 0) {
                file_extension = original_file_name.substring(dot_index);
            }

            // новое уникальное имя файла с расширением.
            String unique_file_name = UUID.randomUUID() + file_extension;
            Path destination_file_path = this._ROOT_LOCATION.resolve(unique_file_name);

            // при ошибке репозитория не дойдет до работы с файловой системой
            this._USER_DETAILS_SERVICE.set_user_avatar_path(user.user_entity().id(), unique_file_name);

            avatar_file.transferTo(destination_file_path);

            // редирект на нужный URL на профиль
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, "/user/profile")
                    .build();

        } catch (Exception e) {
            // Комментарий: Обрабатываются ошибки ввода/вывода.
            log.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Комментарий: Обработчик для отдачи файла по его имени.
     * @param file_name имя файла, запрошенное в URL
     * @return HTTP-ответ с файлом или ошибкой 404
     */
    @GetMapping("/{file_name}")
    public ResponseEntity<Resource> get_avatar(@PathVariable("file_name") String file_name) {
        try {
            // полный путь к файлу.
            Path file_path = this._ROOT_LOCATION.resolve(file_name);
            Resource resource = new UrlResource(file_path.toUri());

            // проверка существования и доступности файла для чтения.
            if (resource.exists() || resource.isReadable()) {
                // Комментарий: Определяется тип контента (MIME-тип).
                String content_type = Files.probeContentType(file_path);
                if (content_type == null) {
                    content_type = "application/octet-stream";
                }

                // Возвращается файл с соответствующими HTTP-заголовками.
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(content_type))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                // Возвращается ошибка, если файл не найден.
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
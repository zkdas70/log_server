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
import java.util.*;

// захотел сделать через рест контролер

/**
 * Контроллер для загрузки и выдачи аватаров.
 * <p>
 * Реализует REST API:
 * <ul>
 *     <li>Загрузка аватара</li>
 *     <li>Удаление предыдущего аватара</li>
 *     <li>Выдача аватара по имени файла</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/avatar")
public class AvatarController {
    /**
     * Имя каталога, в котором хранятся аватары.
     */
    private static final String AVATAR_DIRECTORY_NAME = "avatars";

    /**
     * Допустимые расширения файлов изображений.
     */
    private static final Set<String> _ALLOWED_IMAGE_EXTENSIONS = Set.of(".png", ".jpg", ".jpeg", ".webp", ".svg");
    /**
     * Локальный путь до каталога хранения файлов.
     */
    private final Path _ROOT_LOCATION = Paths.get(System.getProperty("user.home"), AVATAR_DIRECTORY_NAME);

    private final CustomUserDetailsService _USER_DETAILS_SERVICE;

    public AvatarController(CustomUserDetailsService userDetailsService) {
        this._USER_DETAILS_SERVICE = userDetailsService;
    }

    /**
     * Инициализация каталога, если он отсутствует.
     */
    @PostConstruct
    public void init() {
        try {
            // Создание каталога, если он не существуют.
            Files.createDirectories(this._ROOT_LOCATION);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось инициализировать каталог для аватаров!", e);
        }
    }

    /**
     * Определяет расширение файла и проверяет его допустимость.
     *
     * @param avatar_file входной файл
     * @return корректное расширение без точки
     */
    private static String _get_file_extension(MultipartFile avatar_file) throws IllegalArgumentException {
        String original_file_name = avatar_file.getOriginalFilename();
        String file_extension = "";

        int dot_index = Objects.requireNonNull(original_file_name).lastIndexOf('.');
        if (dot_index > 0) {
            file_extension = original_file_name.substring(dot_index);

            if (_ALLOWED_IMAGE_EXTENSIONS.contains(file_extension)) {
                return file_extension;
            }
        }

        throw new IllegalArgumentException(
                "Неподдерживаемый формат файла: '" + file_extension +
                        "'. Разрешены только: " + _ALLOWED_IMAGE_EXTENSIONS
        );

    }

    /**
     * Загружает новый аватар для текущего пользователя.
     *
     * @param user        аутентифицированный пользователь
     * @param avatar_file файл аватара
     * @return перенаправление на страницу профиля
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
                Path old_file_path = this._ROOT_LOCATION.resolve(old_avatar_path);
                Files.deleteIfExists(old_file_path); // ошибка удаления выкенит из try
            }

            String file_extension = _get_file_extension(avatar_file);

            // новое уникальное имя файла с расширением.
            String unique_file_name = UUID.randomUUID() + file_extension;
            Path destination_file_path = this._ROOT_LOCATION.resolve(unique_file_name);

            // при ошибке репозитория не дойдет до работы с файловой системой
            this._USER_DETAILS_SERVICE.set_user_avatar_path(user, unique_file_name);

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
     * Возвращает аватар по имени файла.
     *
     * @param file_name имя файла
     * @return HTTP-ответ с ресурсом или 404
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
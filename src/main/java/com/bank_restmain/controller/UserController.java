package com.bank_restmain.controller;


import com.bank_restmain.dto.UserDto;
import com.bank_restmain.entity.User;
import com.bank_restmain.repository.jpa.UserJpaRepository;
import com.bank_restmain.repository.redis.UserRedisRepository;
import com.bank_restmain.request.UserRequest;
import com.bank_restmain.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
public class UserController extends AbstractController<UserDto, User, UserRequest> {
    private final UserService userService;

    /**
     * REST-контроллер для работы с пользователями.
     * <p>
     * Расширяет {@link AbstractController} и предоставляет эндпоинты для:
     * получения пользователя по email и удаления пользователя по email.
     */

    @Autowired
    public UserController(UserService userService) {
        super(userService);
        this.userService = userService;
    }

    @GetMapping("/find/{email}")
    public ResponseEntity<UserDto> findByEmail(@PathVariable String email) {
        UserDto userDto = userService.findByEmail(email);
        return ResponseEntity.ok(userDto);
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<Void> deleteByEmail(@PathVariable String email) {
        userService.deleteByEmail(email);
        return ResponseEntity.noContent().build();
    }
}

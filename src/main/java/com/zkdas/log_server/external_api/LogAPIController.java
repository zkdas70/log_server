package com.zkdas.log_server.external_api;

import com.zkdas.log_server.external_api.dto.LogDTO;
import com.zkdas.log_server.external_api.dto.LogListDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/log-api")
class LogAPIController {
    @PostMapping("/send-log-to/{program_id}")
    public ResponseEntity<Void> add_program(
            @Valid @RequestBody LogListDTO log_list,
            @PathVariable long program_id
    ) {
// TODO доделать

        return ResponseEntity.ok().build();
    }
}

/* src/main/java/com/chsbk/boilers_web/controllers/BoilerRestController.java */

package com.chsbk.boilers_web.controllers;

import com.chsbk.boilers_web.entities.Boiler;
import com.chsbk.boilers_web.services.BoilersDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Boilers", description = "Эндпоинты для получения состояния котельных")
public class BoilerRestController {

    private final BoilersDataService boilersDataService;

    @Operation(
            summary = "Список котельных",
            description = "Возвращает текущий снимок состояния всех котельных.",
            responses = @ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = Boiler.class)),
                            examples = @ExampleObject(
                                    name = "Пример",
                                    value = "[{\"isOk\":2,\"tPod\":\"16.64\",\"pPod\":\"0.32\",\"tUlica\":\"17.1\",\"tPlan\":\"55\",\"tAlarm\":\"37.85945\",\"imageResId\":1,\"pPodLowFixed\":\"0.3\",\"pPodHighFixed\":\"0.5\",\"tPodFixed\":\"-1\",\"id\":1,\"version\":12108,\"lastUpdated\":1754352525246,\"lastValueChangedTime\":1754352525246}]"
                            )
                    )
            )
    )
    @GetMapping(value = "/boilers", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Boiler>> getBoilers() {
        return ResponseEntity.ok(boilersDataService.getBoilers());
    }
}

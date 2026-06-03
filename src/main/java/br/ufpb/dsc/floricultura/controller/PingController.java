package br.ufpb.dsc.floricultura.controller;

import br.ufpb.dsc.floricultura.dto.PingResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@RestController
public class PingController {

    private static final String STATUS_OK = "ok";
    private static final String SERVICE_NAME = "eq12";

    @GetMapping(value = "/ping", produces = MediaType.APPLICATION_JSON_VALUE)
    public PingResponse ping() {
        String timestamp = LocalDateTime.now()
                .truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new PingResponse(STATUS_OK, SERVICE_NAME, timestamp);
    }
}

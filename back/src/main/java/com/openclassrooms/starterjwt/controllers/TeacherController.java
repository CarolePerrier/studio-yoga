package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.services.TeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherDto> findById(
            @PathVariable("id") Long id) {

        log.debug("Teacher lookup requested");

        return ResponseEntity.ok(
                this.teacherService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<TeacherDto>> findAll() {

        log.debug("Teacher list requested");

        return ResponseEntity.ok(
                this.teacherService.findAll()
        );
    }
}

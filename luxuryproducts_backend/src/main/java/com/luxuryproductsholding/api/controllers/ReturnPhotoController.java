package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.DAO.ReturnPhotoRepository;
import com.luxuryproductsholding.api.models.ReturnPhoto;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.Optional;

@RestController
@RequestMapping("/returns/photo")
public class ReturnPhotoController {
    private final ReturnPhotoRepository returnPhotoRepository;

    public ReturnPhotoController(ReturnPhotoRepository returnPhotoRepository) {
        this.returnPhotoRepository = returnPhotoRepository;
    }

    @GetMapping("/{photoId}")
    public ResponseEntity<Resource> getReturnPhoto(@PathVariable Long photoId) {
        Optional<ReturnPhoto> photoOpt = returnPhotoRepository.findById(photoId);
        if (photoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ReturnPhoto photo = photoOpt.get();
        File file = new File(photo.getPhotoUrl());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        FileSystemResource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + photo.getFileName() + "\"")
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }
} 
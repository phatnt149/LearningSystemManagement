package com.ntp.controllers;

import com.ntp.pojo.Documents;
import com.ntp.pojo.Users;
import com.ntp.service.CategoryService;
import com.ntp.service.DocumentService;
import com.ntp.service.DocumentViewService;
import com.ntp.service.LevelService;
import com.ntp.service.SubjectService;
import com.ntp.service.UserService;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/secure/documents")
@CrossOrigin(origins = "*")
public class ApiDocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private LevelService levelService;

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentViewService documentViewService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDocuments() {

        try {

            return ResponseEntity.ok(
                    documentService.getDocuments()
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load documents failed!"
            );
        }
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getDocumentById(
            @PathVariable("id") int id
    ) {

        try {

            Documents d = documentService.getById(id);

            if (d == null) {
                return ResponseEntity.badRequest().body(
                        "Document not found!"
                );
            }

            return ResponseEntity.ok(d);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load document failed!"
            );
        }
    }

    @PostMapping("/{id}/view")
    @PreAuthorize("hasAnyAuthority('STUDENT','LECTURER')")
    public ResponseEntity<?> addView(
            @PathVariable("id") int id,
            Principal principal
    ) {

        try {

            documentViewService.addView(
                    id,
                    principal.getName()
            );

            return ResponseEntity.ok(
                    "View recorded!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    ex.getMessage()
            );
        }
    }

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN')")
    public ResponseEntity<?> createDocument(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("type") String type,
            @RequestParam("subjectId") int subjectId,
            @RequestParam("categoryId") int categoryId,
            @RequestParam("levelId") int levelId,
            @RequestParam("file") MultipartFile file,
            Principal principal
    ) {

        try {

            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        "File is required!"
                );
            }

            Users user = userService.getUserByUsername(
                    principal.getName()
            );

            if (user == null) {
                return ResponseEntity.badRequest().body(
                        "User not found!"
                );
            }

            Documents d = new Documents();

            d.setTitle(title);
            d.setDescription(description);
            d.setType(type);

            documentService.save(
                    d,
                    file,
                    subjectId,
                    categoryId,
                    levelId,
                    user.getId()
            );

            return ResponseEntity.ok(d);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Create document failed!"
            );
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN')")
    public ResponseEntity<?> updateDocument(
            @PathVariable("id") int id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("type") String type,
            @RequestParam("subjectId") int subjectId,
            @RequestParam("categoryId") int categoryId,
            @RequestParam("levelId") int levelId,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {

        try {

            Documents d = documentService.getById(id);

            if (d == null) {
                return ResponseEntity.badRequest().body(
                        "Document not found!"
                );
            }

            d.setTitle(title);
            d.setDescription(description);
            d.setType(type);

            documentService.save(
                    d,
                    file,
                    subjectId,
                    categoryId,
                    levelId,
                    d.getUploadedBy().getId()
            );

            return ResponseEntity.ok(d);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Update failed!"
            );
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN')")
    public ResponseEntity<?> deleteDocument(
            @PathVariable("id") int id
    ) {

        try {

            Documents d = documentService.getById(id);

            if (d == null) {
                return ResponseEntity.badRequest().body(
                        "Document not found!"
                );
            }

            documentService.delete(id);

            return ResponseEntity.ok(
                    "Delete success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Delete failed!"
            );
        }
    }

    @GetMapping(
            value = "/filter",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> filterDocuments(
            @RequestParam(value = "kw", required = false) String kw,
            @RequestParam(value = "subjectId", required = false) Integer subjectId,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "levelId", required = false) Integer levelId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "8") int size
    ) {
        try {

            List<Documents> docs
                    = documentService.filterDocuments(
                            kw,
                            subjectId,
                            categoryId,
                            levelId,
                            page,
                            size
                    );

            long total
                    = documentService.countDocuments(
                            kw,
                            subjectId,
                            categoryId,
                            levelId
                    );

            return ResponseEntity.ok(
                    Map.of(
                            "content", docs,
                            "page", page,
                            "size", size,
                            "totalElements", total,
                            "totalPages",
                            (int) Math.ceil((double) total / size)
                    )
            );

        } catch (Exception ex) {
            ex.printStackTrace();

            return ResponseEntity.badRequest()
                    .body("Filter failed!");
        }
    }

}

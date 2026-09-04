package br.com.mock.spdata.worker;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock/worker")
public class WorkerDataController {

    private final WorkerDataStore store;

    public WorkerDataController(WorkerDataStore store) {
        this.store = store;
    }

    @PostMapping(
            value = "/receber",
            consumes = MediaType.ALL_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<WorkerDataStore.WorkerMessage> receber(
            @RequestBody(required = false) String payload,
            HttpServletRequest request) {

        store.receive(
                payload,
                request.getContentType(),
                request.getRemoteAddr()
        );

        return ResponseEntity.ok(store.getLatest());
    }

    @GetMapping(
            value = "/ultimo",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<WorkerDataStore.WorkerMessage> ultimo() {
        return ResponseEntity.ok(store.getLatest());
    }

    @DeleteMapping(
            value = "/ultimo",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Void> limpar() {
        store.clear();
        return ResponseEntity.noContent().build();
    }
}

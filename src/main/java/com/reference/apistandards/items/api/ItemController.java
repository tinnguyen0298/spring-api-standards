package com.reference.apistandards.items;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.reference.apistandards.common.error.ResourceNotFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final Map<UUID, ItemResponse> store = new ConcurrentHashMap<>();

    public record ItemRequest(
            @NotBlank(message = "Name is required") String name,
            @Positive(message = "Price must be greater than zero") BigDecimal price) {}

    public record ItemResponse(UUID id, String name, BigDecimal price) {}

    @PostMapping
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest request) {
        ItemResponse item = new ItemResponse(UUID.randomUUID(), request.name().trim(), request.price());
        store.put(item.id(), item);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(item.id())
                .toUri();
        return ResponseEntity.created(location).body(item);
    }

    @GetMapping
    public ResponseEntity<List<ItemResponse>> getAll() {
        return ResponseEntity.ok(List.copyOf(store.values()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getById(@PathVariable UUID id) {
        ItemResponse item = store.get(id);
        if (item == null) {
            throw new ResourceNotFoundException("Item", id.hashCode());
        }
        return ResponseEntity.ok(item);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> update(@PathVariable UUID id, @Valid @RequestBody ItemRequest request) {
        if (!store.containsKey(id)) {
            throw new ResourceNotFoundException("Item", id.hashCode());
        }
        ItemResponse updated = new ItemResponse(id, request.name().trim(), request.price());
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (store.remove(id) == null) {
            throw new ResourceNotFoundException("Item", id.hashCode());
        }
        return ResponseEntity.noContent().build();
    }
}
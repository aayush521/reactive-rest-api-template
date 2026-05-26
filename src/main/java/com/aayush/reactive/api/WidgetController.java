package com.aayush.reactive.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.aayush.reactive.domain.Widget;
import com.aayush.reactive.service.WidgetService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/widgets")
public class WidgetController {

    private final WidgetService widgets;

    public WidgetController(WidgetService widgets) {
        this.widgets = widgets;
    }

    @GetMapping
    public Flux<Widget> list() {
        return widgets.findAll();
    }

    @GetMapping("/{id}")
    public Mono<Widget> getOne(@PathVariable String id) {
        return widgets.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Widget not found: " + id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Widget> create(@Valid @RequestBody CreateWidgetRequest req) {
        return widgets.create(req.name(), req.description(), req.quantity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return widgets.deleteById(id);
    }

    public record CreateWidgetRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description,
            @Min(0) int quantity
    ) {}
}

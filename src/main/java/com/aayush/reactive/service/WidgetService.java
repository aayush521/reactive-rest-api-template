package com.aayush.reactive.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.aayush.reactive.domain.Widget;
import com.aayush.reactive.repository.WidgetRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class WidgetService {

    private final WidgetRepository widgets;

    public WidgetService(WidgetRepository widgets) {
        this.widgets = widgets;
    }

    public Flux<Widget> findAll() {
        return widgets.findAll();
    }

    public Mono<Widget> findById(String id) {
        return widgets.findById(id);
    }

    public Mono<Widget> create(String name, String description, int quantity) {
        return widgets.save(new Widget(
                UUID.randomUUID().toString(),
                name,
                description,
                quantity,
                Instant.now()
        ));
    }

    public Mono<Void> deleteById(String id) {
        return widgets.deleteById(id);
    }
}

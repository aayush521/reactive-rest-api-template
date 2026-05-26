package com.aayush.reactive.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.aayush.reactive.domain.Widget;

public interface WidgetRepository extends ReactiveMongoRepository<Widget, String> {
}

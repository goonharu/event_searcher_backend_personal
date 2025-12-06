package com.example.ssc.stage;

public class StagesService {

    private StagesRepository repository;

    public StagesService(StagesRepository repository) {
        this.repository = repository;
    }

    public Stages getById(Long id) {
        return repository.findById(id).get();
    }

}

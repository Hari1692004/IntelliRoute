package com.intelliroute.ticket.config;

import ai.djl.Model;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class ModelConfig {

    @Bean(name = "classificationModel")
    public Model classificationModel() throws IOException {
        // Configure the model criteria
        Criteria<String, ai.djl.modality.Classifications> criteria = Criteria.builder()
                .setTypes(String.class, ai.djl.modality.Classifications.class)
                .optModelUrls("classpath:/models/classification/")
                .build();

        // Load the model
        try (ZooModel<String, ai.djl.modality.Classifications> zooModel = criteria.loadModel()) {
            return zooModel.getWrappedModel();
        }
    }
}

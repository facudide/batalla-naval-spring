package ort.da.obligatorioDA.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ort.da.obligatorioDA.model.Facade;

@Configuration 
public class BattleAppConfig {
    @Bean
    public Facade facade(){
        return Facade.getInstance();
    }
}
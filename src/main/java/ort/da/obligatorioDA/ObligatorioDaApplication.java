package ort.da.obligatorioDA;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import ort.da.obligatorioDA.model.DataLoader;

@SpringBootApplication
public class ObligatorioDaApplication {

	public static void main(String[] args) {
		DataLoader.load();
		SpringApplication.run(ObligatorioDaApplication.class, args);
	}

}
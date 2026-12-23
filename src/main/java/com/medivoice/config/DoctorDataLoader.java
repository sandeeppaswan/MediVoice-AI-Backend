package com.medivoice.config;

import com.medivoice.model.Doctor;
import com.medivoice.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DoctorDataLoader {
@Bean
CommandLineRunner
loadDoctors(DoctorRepository repository){
    return args ->{
        if(repository.count() == 0){

            repository.save(new Doctor(
                    1L,
                    "Dr. Mintrose Yadav",
                    "Neurologist",
                    "10:00AM - 1:00PM"
            ));
            repository.save(new Doctor(
                    2L,
                    "Dr.Suraydip Paswan",
                    "M.B.B.S",
                    "2:00PM - 5:00PM"
            ));
            repository.save(new Doctor(
                    3L,
                    "Dr.Sachitanand Singh",
                    "Cardiologist",
                    "9:00AM - 12:00PM"
            ));
            System.out.println("Sample doctors inserted");
        }
    };
}
}

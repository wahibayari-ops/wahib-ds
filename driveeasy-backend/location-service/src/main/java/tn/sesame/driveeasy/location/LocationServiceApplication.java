package tn.sesame.driveeasy.location;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class LocationServiceApplication {
  public static void main(String[] args){SpringApplication.run(LocationServiceApplication.class,args);}
  @Bean @LoadBalanced RestTemplate restTemplate(){return new RestTemplate();}
}

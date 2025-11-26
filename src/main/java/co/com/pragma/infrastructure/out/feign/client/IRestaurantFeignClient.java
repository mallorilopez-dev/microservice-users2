package co.com.pragma.infrastructure.out.feign.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "microservice-food-court", url = "http://localhost:8082/api/v1")
public interface IRestaurantFeignClient {

    @GetMapping("/{ownerId}/{restaurantId}")
    boolean existsByOwnerIdAndRestaurantId(@PathVariable("ownerId")  Long ownerId, @PathVariable("restaurantId") Long restaurantId);
}

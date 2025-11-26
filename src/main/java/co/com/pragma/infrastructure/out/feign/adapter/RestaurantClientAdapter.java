package co.com.pragma.infrastructure.out.feign.adapter;


import co.com.pragma.domain.spi.IRestaurantClientPort;
import co.com.pragma.infrastructure.out.feign.client.IRestaurantFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class RestaurantClientAdapter implements IRestaurantClientPort {

    private final IRestaurantFeignClient restaurantFeignClient;

    @Override
    public Boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId) {
        try {
            boolean response = restaurantFeignClient.existsByOwnerIdAndRestaurantId(ownerId, restaurantId);
            log.info("Restaurante obtenido para ownerId ", response);
            return response;

        } catch (FeignException.NotFound e) {
            log.warn("Relacion no encontrada", e);
            return false;
        } catch (Exception e) {
            log.error("Error al comunicarse con microservice-food-court al consultar ownerId: {}", ownerId, e);
            return false;
        }
    }
}

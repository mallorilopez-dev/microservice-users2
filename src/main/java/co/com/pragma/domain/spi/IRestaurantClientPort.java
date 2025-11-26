package co.com.pragma.domain.spi;

public interface IRestaurantClientPort {

    Boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId);
}

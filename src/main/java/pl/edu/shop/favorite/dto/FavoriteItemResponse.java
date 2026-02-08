package pl.edu.shop.favorite.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FavoriteItemResponse {
    private Long productId;
    private String name;
    private String image;
}

package com.eurasia.pro_skill.converter;

import com.eurasia.pro_skill.domain.Sku;
import com.eurasia.pro_skill.entity.SkuEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-25T09:15:58+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Oracle Corporation)"
)
@Component
public class SkuConverterImpl implements SkuConverter {

    @Override
    public Sku toDomain(SkuEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Sku sku = new Sku();

        sku.setId( entity.getId() );
        sku.setCode( entity.getCode() );
        sku.setName( entity.getName() );
        sku.setUnit( entity.getUnit() );
        sku.setCreatedAt( entity.getCreatedAt() );
        sku.setOnHand( entity.getOnHand() );

        return sku;
    }
}

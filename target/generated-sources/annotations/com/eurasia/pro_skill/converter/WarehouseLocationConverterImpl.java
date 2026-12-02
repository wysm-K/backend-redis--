package com.eurasia.pro_skill.converter;

import com.eurasia.pro_skill.domain.WarehouseLocation;
import com.eurasia.pro_skill.entity.WarehouseLocationEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-25T09:15:58+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Oracle Corporation)"
)
@Component
public class WarehouseLocationConverterImpl implements WarehouseLocationConverter {

    @Override
    public WarehouseLocation toDomain(WarehouseLocationEntity entity) {
        if ( entity == null ) {
            return null;
        }

        WarehouseLocation.WarehouseLocationBuilder warehouseLocation = WarehouseLocation.builder();

        warehouseLocation.id( entity.getId() );
        warehouseLocation.zoneId( entity.getZoneId() );
        warehouseLocation.code( entity.getCode() );
        warehouseLocation.name( entity.getName() );
        warehouseLocation.spec( entity.getSpec() );
        warehouseLocation.status( entity.getStatus() );
        warehouseLocation.createdAt( entity.getCreatedAt() );
        warehouseLocation.updatedAt( entity.getUpdatedAt() );

        return warehouseLocation.build();
    }
}

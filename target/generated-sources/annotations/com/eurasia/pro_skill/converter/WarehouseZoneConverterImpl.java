package com.eurasia.pro_skill.converter;

import com.eurasia.pro_skill.domain.WarehouseZone;
import com.eurasia.pro_skill.entity.WarehouseZoneEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-25T09:15:58+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Oracle Corporation)"
)
@Component
public class WarehouseZoneConverterImpl implements WarehouseZoneConverter {

    @Override
    public WarehouseZone toDomain(WarehouseZoneEntity entity) {
        if ( entity == null ) {
            return null;
        }

        WarehouseZone.WarehouseZoneBuilder warehouseZone = WarehouseZone.builder();

        warehouseZone.id( entity.getId() );
        warehouseZone.warehouseId( entity.getWarehouseId() );
        warehouseZone.code( entity.getCode() );
        warehouseZone.name( entity.getName() );
        warehouseZone.type( entity.getType() );
        warehouseZone.status( entity.getStatus() );
        warehouseZone.createdAt( entity.getCreatedAt() );
        warehouseZone.updatedAt( entity.getUpdatedAt() );

        return warehouseZone.build();
    }
}

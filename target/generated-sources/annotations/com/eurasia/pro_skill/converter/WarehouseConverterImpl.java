package com.eurasia.pro_skill.converter;

import com.eurasia.pro_skill.domain.Warehouse;
import com.eurasia.pro_skill.entity.WarehouseEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-25T09:15:58+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Oracle Corporation)"
)
@Component
public class WarehouseConverterImpl implements WarehouseConverter {

    @Override
    public Warehouse toDomain(WarehouseEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Warehouse.WarehouseBuilder warehouse = Warehouse.builder();

        warehouse.id( entity.getId() );
        warehouse.code( entity.getCode() );
        warehouse.name( entity.getName() );
        warehouse.type( entity.getType() );
        warehouse.address( entity.getAddress() );
        warehouse.manager( entity.getManager() );
        warehouse.phone( entity.getPhone() );
        warehouse.status( entity.getStatus() );
        warehouse.capacity( entity.getCapacity() );
        warehouse.createdAt( entity.getCreatedAt() );
        warehouse.updatedAt( entity.getUpdatedAt() );

        return warehouse.build();
    }

    @Override
    public WarehouseEntity toEntity(Warehouse domain) {
        if ( domain == null ) {
            return null;
        }

        WarehouseEntity warehouseEntity = new WarehouseEntity();

        warehouseEntity.setId( domain.getId() );
        warehouseEntity.setCode( domain.getCode() );
        warehouseEntity.setName( domain.getName() );
        warehouseEntity.setType( domain.getType() );
        warehouseEntity.setAddress( domain.getAddress() );
        warehouseEntity.setManager( domain.getManager() );
        warehouseEntity.setPhone( domain.getPhone() );
        warehouseEntity.setStatus( domain.getStatus() );
        warehouseEntity.setCapacity( domain.getCapacity() );
        warehouseEntity.setCreatedAt( domain.getCreatedAt() );
        warehouseEntity.setUpdatedAt( domain.getUpdatedAt() );

        return warehouseEntity;
    }
}

package com.officesupply.factory;

import com.officesupply.dto.SupplyRequestCreateDTO;
import com.officesupply.model.SupplyRequest;
import com.officesupply.model.User;
import org.springframework.stereotype.Component;

@Component
public class SupplyRequestFactory {

    public SupplyRequest createFromDTO(SupplyRequestCreateDTO dto, User employee) {
        SupplyRequest request = new SupplyRequest();
        request.setEmployee(employee);
        request.setItemName(dto.getItemName());
        request.setQuantity(dto.getQuantity());
        request.setRemarks(dto.getRemarks());
        return request;
    }
}

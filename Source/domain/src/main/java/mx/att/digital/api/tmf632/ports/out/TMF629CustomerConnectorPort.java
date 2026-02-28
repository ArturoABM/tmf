package mx.att.digital.api.tmf632.ports.out;

import java.util.List;

import mx.att.digital.api.tmf632.models.TMF629CustomRequest;
import mx.att.digital.api.tmf632.models.TMF629CustomResponse;

public interface TMF629CustomerConnectorPort {


    List<TMF629CustomResponse> addUser(List<TMF629CustomRequest> request,String msisdn);

}


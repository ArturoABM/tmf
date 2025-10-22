package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;

@Component
public class PartyResponseAdapter {

  private static String getString(Object src, String... names){
    for(String n: names){
      String g = "get" + Character.toUpperCase(n.charAt(0)) + n.substring(1);
      try {
        Method m = src.getClass().getMethod(g);
        Object v = m.invoke(src);
        if(v != null) return v.toString();
      } catch(Exception ignored){}
      try {
        Field f = src.getClass().getDeclaredField(n);
        f.setAccessible(true);
        Object v = f.get(src);
        if(v != null) return v.toString();
      } catch(Exception ignored){}
    }
    return null;
  }

  private static Boolean getBoolean(Object src, String... names){
    for(String n: names){
      try {
        String g = (n.startsWith("is") ? n : "is" + Character.toUpperCase(n.charAt(0)) + n.substring(1));
        Method m = null;
        try { m = src.getClass().getMethod(g); } catch (Exception e) {}
        if(m != null){
          Object v = m.invoke(src);
          if(v instanceof Boolean) return (Boolean)v;
        }
        Field f = src.getClass().getDeclaredField(n);
        f.setAccessible(true);
        Object v = f.get(src);
        if(v instanceof Boolean) return (Boolean)v;
      } catch(Exception ignored){}
    }
    return null;
  }

  private static String derivePlatformFromId(String id){
    if (id == null) return "postpaid";
    CRC32 crc = new CRC32();
    crc.update(id.getBytes());
    long v = crc.getValue();
    return (v % 2 == 0) ? "postpaid" : "prepaid";
  }

  private static List<ExternalReference> buildExternalRefs(String platform, String id){
    List<ExternalReference> list = new ArrayList<>();
    ExternalReference er = new ExternalReference();
    er.setExternalIdentifierType("partyId");
    er.setId((platform.equals("postpaid") ? "AMD-" : "MTX-") + (id == null ? "" : id));
    er.setOwner(platform.equals("postpaid") ? "amdocs" : "matrixx");
    list.add(er);
    return list;
  }

  public Individual toIndividualDto(IndividualDomain domain, String segment){
    Individual dto = new Individual();
    String id = getString(domain, "id", "partyId", "code");
    dto.setId(id);
    dto.setName(getString(domain, "name", "fullName", "displayName"));
    dto.setStatus(getString(domain, "status", "state"));
    dto.setType("Individual");
    dto.setBaseType("Party");
    dto.setSchemaLocation("https://schemas.company.com/tmf632/Individual");
    dto.setHref("/partyManagement/v5/individual/" + (id == null ? "" : id));

    String platform = (segment == null || segment.isBlank()) ? derivePlatformFromId(id) : segment;

    List<Map<String,Object>> cm = new ArrayList<>();
    Map<String,Object> phone = new HashMap<>();
    phone.put("type","phone");
    phone.put("preferred", true);
    Map<String,Object> phoneMedium = new HashMap<>();
    phoneMedium.put("number","+52-55-5555-0000");
    phone.put("medium", phoneMedium);
    cm.add(phone);
    Map<String,Object> email = new HashMap<>();
    email.put("type","email");
    email.put("preferred", false);
    Map<String,Object> emailMedium = new HashMap<>();
    emailMedium.put("emailAddress","juan.perez@example.com");
    email.put("medium", emailMedium);
    cm.add(email);
    dto.setContactMedium(cm);

    List<Map<String,Object>> ch = new ArrayList<>();
    Map<String,Object> plat = new HashMap<>();
    plat.put("name","platform");
    plat.put("value", platform);
    plat.put("valueType","string");
    ch.add(plat);
    dto.setCharacteristic(ch);

    dto.setExternalReference(buildExternalRefs(platform, id));
    return dto;
  }

  public Organization toOrganizationDto(OrganizationDomain domain, String segment){
    Organization dto = new Organization();
    String id = getString(domain, "id", "organizationId", "code");
    dto.setId(id);
    dto.setName(getString(domain, "name", "legalName"));
    dto.setStatus(getString(domain, "status", "state"));
    dto.setType("Organization");
    dto.setBaseType("Party");
    dto.setSchemaLocation("https://schemas.company.com/tmf632/Organization");
    dto.setHref("/partyManagement/v5/organization/" + (id == null ? "" : id));

    String platform = (segment == null || segment.isBlank()) ? derivePlatformFromId(id) : segment;

    Boolean legal = getBoolean(domain, "isLegalEntity", "legalEntity");
    dto.setIsLegalEntity(legal != null ? legal.booleanValue() : true);
    String trading = getString(domain, "tradingName", "commercialName");
    dto.setTradingName(trading != null ? trading : dto.getName());

    List<Map<String,Object>> cm = new ArrayList<>();
    Map<String,Object> email = new HashMap<>();
    email.put("type","email");
    email.put("preferred", true);
    Map<String,Object> emailMedium = new HashMap<>();
    emailMedium.put("emailAddress","contacto@acme.com");
    email.put("medium", emailMedium);
    cm.add(email);
    dto.setContactMedium(cm);

    List<Map<String,Object>> ch = new ArrayList<>();
    Map<String,Object> plat = new HashMap<>();
    plat.put("name","platform");
    plat.put("value", platform);
    plat.put("valueType","string");
    ch.add(plat);
    dto.setCharacteristic(ch);

    Organization.TimePeriod tp = new Organization.TimePeriod();
    tp.setStartDateTime("2025-01-01T00:00:00Z");
    tp.setEndDateTime("2026-01-01T00:00:00Z");
    dto.setExistsDuring(tp);

    dto.setExternalReference(buildExternalRefs(platform, id));
    return dto;
  }
}

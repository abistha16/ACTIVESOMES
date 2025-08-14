package com.exosomes.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class FedExService {
  private final RestTemplate http = new RestTemplate();
  private final ObjectMapper om = new ObjectMapper();
  private final String clientId;
  private final String clientSecret;
  private final String baseUrl;
  private final String accountNumber;
  private final Map<String,String> shipper;

  private String accessToken;
  private Instant tokenExpiry;

  public FedExService(
      @Value("${app.fedex.clientId}") String clientId,
      @Value("${app.fedex.clientSecret}") String clientSecret,
      @Value("${app.fedex.baseUrl}") String baseUrl,
      @Value("${app.fedex.accountNumber}") String accountNumber,
      @Value("#{${app.fedex.shipper}}") Map<String,String> shipper) {
    this.clientId = clientId;
    this.clientSecret = clientSecret;
    this.baseUrl = baseUrl;
    this.accountNumber = accountNumber;
    this.shipper = shipper;
  }

  private void ensureToken(){
    if(accessToken != null && tokenExpiry != null && tokenExpiry.isAfter(Instant.now().plusSeconds(60))) return;
    String url = baseUrl + "/oauth/token";
    HttpHeaders h = new HttpHeaders();
    h.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    String body = "grant_type=client_credentials&client_id=" + clientId + "&client_secret=" + clientSecret;
    ResponseEntity<String> resp = http.exchange(url, HttpMethod.POST, new HttpEntity<>(body, h), String.class);
    try {
      JsonNode j = om.readTree(resp.getBody());
      accessToken = j.path("access_token").asText();
      long exp = j.path("expires_in").asLong(3000L);
      tokenExpiry = Instant.now().plusSeconds(exp);
    } catch (Exception e) {
      throw new RuntimeException("FedEx token parse error", e);
    }
  }

  public String createLabel(Map<String,Object> shipTo, boolean dryIce){
    try{
      ensureToken();
      String url = baseUrl + "/ship/v1/shipments";
      HttpHeaders h = new HttpHeaders();
      h.setContentType(MediaType.APPLICATION_JSON);
      h.setBearerAuth(accessToken);

      Map<String,Object> req = new HashMap<>();
      req.put("labelResponseOptions","URL_ONLY");
      req.put("accountNumber", Map.of("value", accountNumber));

      Map<String,Object> requestedShipment = new HashMap<>();
      requestedShipment.put("serviceType","PRIORITY_OVERNIGHT");
      requestedShipment.put("packagingType","YOUR_PACKAGING");

      Map<String,Object> shipperParty = Map.of(
        "contact", Map.of("personName", shipper.get("name"), "phoneNumber", shipper.get("phone")),
        "address", Map.of("streetLines", new String[]{ shipper.get("line1") },
                          "city", shipper.get("city"), "stateOrProvinceCode", shipper.get("state"),
                          "postalCode", shipper.get("postal"), "countryCode", shipper.get("country"))
      );
      Map<String,Object> recipientParty = Map.of(
        "contact", Map.of("personName", shipTo.get("name"), "phoneNumber", shipTo.getOrDefault("phone","+1")),
        "address", Map.of("streetLines", new Object[]{ shipTo.get("line1"), shipTo.getOrDefault("line2","") },
                          "city", shipTo.get("city"), "stateOrProvinceCode", shipTo.get("state"),
                          "postalCode", shipTo.get("postal"), "countryCode", shipTo.get("country"))
      );
      requestedShipment.put("shipper", shipperParty);
      requestedShipment.put("recipient", recipientParty);

      // One package, 1 lb default
      Map<String,Object> weight = Map.of("units","LB","value", 1);
      Map<String,Object> pkg = new HashMap<>();
      pkg.put("weight", weight);
      requestedShipment.put("requestedPackageLineItems", new Object[]{ pkg });

      if(dryIce){
        Map<String,Object> dg = new HashMap<>();
        Map<String,Object> ice = new HashMap<>();
        Map<String,Object> iceWeight = new HashMap<>();
        iceWeight.put("units","KG");
        iceWeight.put("value", 2);
        ice.put("weight", iceWeight);
        dg.put("dryIce", ice);
        dg.put("accessibility","ACCESSIBLE");
        requestedShipment.put("dangerousGoods", dg);
      }

      req.put("requestedShipment", requestedShipment);

      ResponseEntity<String> resp = http.exchange(url, HttpMethod.POST, new HttpEntity<>(req, h), String.class);
      JsonNode body = om.readTree(resp.getBody());
      // Try common paths for tracking
      String tracking =
          body.path("output").path("transactionShipments").path(0).path("masterTrackingNumber").asText(null);
      if(tracking == null || tracking.isEmpty()){
        tracking = body.path("output").path("transactionShipments").path(0).path("pieceResponses").path(0).path("trackingNumber").asText("FEDEX-TRACK-PENDING");
      }
      return tracking;
    }catch(RestClientException ex){
      return "FEDEX-TRACK-ERROR";
    }catch(Exception e){
      return "FEDEX-TRACK-PARSE";
    }
  }
}

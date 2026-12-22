package com.bluesteel.adapters.in.web.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.net.Inet6Address;
import java.net.InetAddress;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Resolves a soft client-IP signal without trusting an arbitrary leftmost forwarding entry. */
@Component
public class ClientIpResolver {

  private final int trustedProxyHops;

  public ClientIpResolver(@Value("${auth.client-ip.trusted-proxy-hops:0}") int trustedProxyHops) {
    if (trustedProxyHops < 0) {
      throw new IllegalArgumentException("auth.client-ip.trusted-proxy-hops must not be negative");
    }
    this.trustedProxyHops = trustedProxyHops;
  }

  public String resolve(HttpServletRequest request) {
    String remoteAddress = request.getRemoteAddr();
    if (trustedProxyHops == 0) {
      return remoteAddress;
    }

    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded == null || forwarded.isBlank()) {
      return remoteAddress;
    }

    String[] entries = forwarded.split(",");
    int index = entries.length - trustedProxyHops;
    if (index < 0) {
      return remoteAddress;
    }

    String candidate = entries[index].trim();
    return isValidIp(candidate) ? candidate : remoteAddress;
  }

  private boolean isValidIp(String value) {
    if (value == null || value.isBlank()) {
      return false;
    }
    if (value.contains(":")) {
      if (value.contains("%")) {
        return false;
      }
      try {
        return InetAddress.getByName(value) instanceof Inet6Address;
      } catch (Exception ex) {
        return false;
      }
    }
    String[] octets = value.split("\\.", -1);
    if (octets.length != 4) {
      return false;
    }
    for (String octet : octets) {
      if (!octet.matches("\\d{1,3}")) {
        return false;
      }
      int number = Integer.parseInt(octet);
      if (number > 255) {
        return false;
      }
    }
    return true;
  }
}

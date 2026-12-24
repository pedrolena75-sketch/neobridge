package net.neoforged.neoforge.network;

public class DualStackUtils {
   private static final java.lang.String INITIAL_PREFER_IPv4_STACK = null;
   private static final java.lang.String INITIAL_PREFER_IPv6_ADDRESSES = null;
   private static final org.slf4j.Logger LOGGER = null;
   public DualStackUtils() {
   }
   public static void initialise() {
   }
   public static boolean checkIPv6(java.lang.String p0) {
      return false;
   }
   public static boolean checkIPv6(java.net.InetAddress p0) {
      return false;
   }
   public static java.net.InetAddress getLocalAddress() {
      return (java.net.InetAddress)dev.neobridge.runtime.LateLink.stub(java.net.InetAddress.class, null, DualStackUtils.class, "net/neoforged/neoforge/network/DualStackUtils", "getLocalAddress");
   }
   public static java.lang.String getMulticastGroup() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, DualStackUtils.class, "net/neoforged/neoforge/network/DualStackUtils", "getMulticastGroup");
   }
   public static void logInitialPreferences() {
   }
   public static java.lang.String getAddressString(java.net.SocketAddress p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, DualStackUtils.class, "net/neoforged/neoforge/network/DualStackUtils", "getAddressString");
   }
}

/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class CrashReportCallables {
   private static final List<CrashReportCallables.Header> HEADERS = Collections.synchronizedList(new ArrayList<>());

   private CrashReportCallables() {
   }

   public static void registerCrashCallable(String headerName, Supplier<String> reportGenerator) {
      HEADERS.add(new CrashReportCallables.Header(headerName, reportGenerator, () -> true));
   }

   public static void registerCrashCallable(String headerName, Supplier<String> reportGenerator, BooleanSupplier active) {
      HEADERS.add(new CrashReportCallables.Header(headerName, reportGenerator, active));
   }

   public static List<CrashReportCallables.Header> neobridge$headers() {
      return List.copyOf(HEADERS);
   }

   public record Header(String name, Supplier<String> generator, BooleanSupplier active) {
   }
}

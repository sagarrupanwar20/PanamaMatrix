package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

public class NativeOffHeapMath {

    public static void main(String[] args) throws Throwable {

        int count = 4;
        double[] inputs = {0.0, 1.0, 2.0, 3.0};

        try (Arena arena = Arena.ofConfined()) {

            MemorySegment values = arena.allocate(
                ValueLayout.JAVA_DOUBLE,
                count
            );

            for (int i = 0; i < count; i++) {
                values.setAtIndex(ValueLayout.JAVA_DOUBLE, i, inputs[i]);
            }

            Linker linker = Linker.nativeLinker();

            SymbolLookup library = SymbolLookup.libraryLookup(
                Path.of("native", "panamamatrix.dll").toAbsolutePath(),
                arena
            );

            MemorySegment symbol = library.find("apply_exp")
                .orElseThrow();

            MethodHandle applyExp = linker.downcallHandle(
                symbol,
                FunctionDescriptor.ofVoid(
                    ValueLayout.ADDRESS,
                    ValueLayout.JAVA_LONG
                )
            );

            applyExp.invokeExact(values, (long) count);

            System.out.println("Native C Off-Heap Math");
            System.out.println("DLL: panamamatrix.dll");

            boolean successful = true;

            for (int i = 0; i < count; i++) {
                double result = values.getAtIndex(
                    ValueLayout.JAVA_DOUBLE,
                    i
                );

                double expected = Math.exp(inputs[i]);

                System.out.println(
                    "exp(" + inputs[i] + ") = " + result
                );

                if (Math.abs(result - expected) > 0.000000001) {
                    successful = false;
                }
            }

            System.out.println("Native C Calculation Successful: " + successful);
        }
    }
}
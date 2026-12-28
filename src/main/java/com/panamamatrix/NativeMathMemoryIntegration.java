package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class NativeMathMemoryIntegration {

    public static void main(String[] args) throws Throwable {

        try (Arena arena = Arena.ofConfined()) {

            MemorySegment memory = arena.allocate(16);

            memory.set(ValueLayout.JAVA_DOUBLE, 0, 2.0);

            Linker linker = Linker.nativeLinker();

            SymbolLookup library =
                    SymbolLookup.libraryLookup("msvcrt.dll", arena);

            var symbol = library.find("exp")
                    .orElseThrow(() ->
                            new UnsatisfiedLinkError("exp function not found"));

            MethodHandle expFunction = linker.downcallHandle(
                    symbol,
                    FunctionDescriptor.of(
                            ValueLayout.JAVA_DOUBLE,
                            ValueLayout.JAVA_DOUBLE
                    )
            );

            double input = memory.get(ValueLayout.JAVA_DOUBLE, 0);

            double nativeResult =
                    (double) expFunction.invokeExact(input);

            memory.set(ValueLayout.JAVA_DOUBLE, 8, nativeResult);

            double finalResult =
                    memory.get(ValueLayout.JAVA_DOUBLE, 8);

            System.out.println("Native Math and Off-Heap Integration");
            System.out.println("Input from Off-Heap Memory: " + input);
            System.out.println("Native C exp() Result: " + nativeResult);
            System.out.println("Result Stored in Off-Heap Memory: "
                    + finalResult);
            System.out.println("Java Math.exp() Result: " + Math.exp(input));
            System.out.println("Integration Successful: "
                    + (finalResult == Math.exp(input)));
        }
    }
}
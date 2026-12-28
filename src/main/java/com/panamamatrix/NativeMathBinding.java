package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class NativeMathBinding {

    public static void main(String[] args) throws Throwable {

        try (Arena arena = Arena.ofConfined()) {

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

            double input = 2.0;
            double result = (double) expFunction.invokeExact(input);

            System.out.println("Native C Math Library Binding");
            System.out.println("Library: msvcrt.dll");
            System.out.println("Function: exp()");
            System.out.println("Input: " + input);
            System.out.println("Native Result: " + result);
            System.out.println("Java Result: " + Math.exp(input));
        }
    }
}
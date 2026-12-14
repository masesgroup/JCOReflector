package com.yourpackage;

import org.mases.jcobridge.netreflection.JCOReflector;
import system.Console;

public class YourMainClass {
    public static void main(String[] args) throws Throwable {
        // init handles -preparedefaultrtandrun and the other options of JCOReflector
        JCOReflector.init(args);
        Console.WriteLine("Hello from .NET");
    }
}

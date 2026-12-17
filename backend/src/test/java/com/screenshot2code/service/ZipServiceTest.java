package com.screenshot2code.service;

import com.screenshot2code.model.Project;
import org.junit.jupiter.api.Test;
import java.util.zip.ZipInputStream;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

class ZipServiceTest {
    @Test void createsExpectedFiles() throws Exception {
        Project p=new Project(); p.setName("Demo"); p.setHtml("<main/>"); p.setCss("main{}"); p.setJavascript("console.log(1)");
        byte[] bytes=new ZipService().create(p); assertTrue(bytes.length>50);
        try(var zin=new ZipInputStream(new ByteArrayInputStream(bytes))){
            var names=new java.util.ArrayList<String>();
            for(var e=zin.getNextEntry();e!=null;e=zin.getNextEntry()) names.add(e.getName());
            assertEquals(java.util.List.of("index.html","styles.css","script.js","README.md"),names);
        }
    }
}

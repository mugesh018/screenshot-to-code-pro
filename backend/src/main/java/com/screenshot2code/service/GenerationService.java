package com.screenshot2code.service;

import com.screenshot2code.dto.GenerationDtos.GeneratedCode;
import com.screenshot2code.dto.ProjectDtos.ProjectResponse;
import com.screenshot2code.exception.ApiException;
import com.screenshot2code.vision.VisionProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class GenerationService {
    private static final Set<String> TYPES=Set.of("image/png","image/jpeg","image/webp");
    private final Map<String,VisionProvider> providers; private final ProjectService projects;
    public GenerationService(List<VisionProvider> providers,ProjectService projects){this.providers=providers.stream().collect(java.util.stream.Collectors.toUnmodifiableMap(p->p.name().toUpperCase(),p->p));this.projects=projects;}
    public ProjectResponse generate(String email,MultipartFile file,String requestedProvider,String projectName){
        validate(file); String providerName=(requestedProvider==null||requestedProvider.isBlank()?"MOCK":requestedProvider).toUpperCase(); VisionProvider provider=providers.get(providerName); if(provider==null) throw new ApiException(HttpStatus.BAD_REQUEST,"Unsupported provider: "+providerName);
        try { GeneratedCode code=provider.generate(file.getBytes(),file.getContentType()); String name=(projectName==null||projectName.isBlank()?"Screenshot Project":projectName.trim()); return com.screenshot2code.dto.ProjectDtos.ProjectResponse.from(projects.save(email,name,code.html(),code.css(),code.javascript(),provider.name(),file.getContentType())); }
        catch(ApiException e){throw e;} catch(Exception e){throw new ApiException(HttpStatus.BAD_GATEWAY,"Could not process screenshot.");}
    }
    private void validate(MultipartFile file){if(file==null||file.isEmpty())throw new ApiException(HttpStatus.BAD_REQUEST,"Screenshot is required."); if(file.getSize()>5_000_000)throw new ApiException(HttpStatus.BAD_REQUEST,"Screenshot must be 5 MB or smaller."); if(!TYPES.contains(file.getContentType()))throw new ApiException(HttpStatus.BAD_REQUEST,"Only PNG, JPEG and WebP screenshots are supported.");}
}

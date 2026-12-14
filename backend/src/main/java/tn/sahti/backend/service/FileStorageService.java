package tn.sahti.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private final Path root;

    public FileStorageService(@Value("${sahti.upload-dir}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String storePdf(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " est obligatoire");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " dépasse 5 Mo");
        }
        try (InputStream in = file.getInputStream()) {
            String head = new String(in.readNBytes(5), StandardCharsets.US_ASCII);
            if (!"%PDF-".equals(head)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " doit être un fichier PDF");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lecture du fichier impossible");
        }
        String name = UUID.randomUUID() + ".pdf";
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Enregistrement du fichier impossible");
        }
        return name;
    }

    public String storeFoodImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez une photo");
        if (file.getSize() > MAX_SIZE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La photo dépasse 5 Mo");
        String extension;
        try (InputStream in=file.getInputStream()) {
            byte[] head=in.readNBytes(12);
            if(head.length>=8 && (head[0]&255)==0x89 && head[1]==0x50 && head[2]==0x4e && head[3]==0x47 && head[4]==0x0d && head[5]==0x0a && head[6]==0x1a && head[7]==0x0a) extension="png";
            else if(head.length>=3 && (head[0]&255)==0xff && (head[1]&255)==0xd8 && (head[2]&255)==0xff) extension="jpg";
            else if(head.length>=12 && new String(head,0,4,StandardCharsets.US_ASCII).equals("RIFF") && new String(head,8,4,StandardCharsets.US_ASCII).equals("WEBP")) extension="webp";
            else throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Format accepté : JPG, PNG ou WebP");
        } catch(IOException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Lecture de la photo impossible"); }
        String name=UUID.randomUUID()+"."+extension;
        try(InputStream in=file.getInputStream()) { Files.copy(in,root.resolve(name),StandardCopyOption.REPLACE_EXISTING); }
        catch(IOException e) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Enregistrement de la photo impossible"); }
        return name;
    }

    public void delete(String name) {
        if(name==null || name.isBlank()) return;
        Path p=root.resolve(name).normalize();
        if(!p.startsWith(root)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Chemin de fichier invalide");
        try { Files.deleteIfExists(p); }
        catch(IOException e) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Suppression de la photo impossible"); }
    }

    public Resource load(String name) {
        Path p = root.resolve(name).normalize();
        if (!p.startsWith(root) || !Files.exists(p)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable");
        }
        return new FileSystemResource(p);
    }
}

package sk.upjs.ics.restServer;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import sk.upjs.ics.Factory;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.majors.MajorDao;



@RestController
@RequestMapping("/majors")
public class MajorRestController {

    private final MajorDao majorDao = Factory.INSTANCE.getMajorDao();

    @GetMapping
    public List<Major> getAllMajors(@RequestParam(value = "q", required = false) String query) {
        List<Major> majors = majorDao.findAll();
        return filterMajors(majors, query);
    }

    
    @GetMapping("/{id}")
    public Major getMajor(@PathVariable("id") long id) {
        Major major = majorDao.findById(id);
        if (major == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Major not found: " + id);
        }
        return major;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Major create(@RequestBody Major major) {
        try {
            return majorDao.create(major.withId(null));
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Major code already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public Major update(@PathVariable("id") long id, @RequestBody Major major) {
        Major existing = majorDao.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Major not found: " + id);
        }
        try {
            return majorDao.update(major.withId(id));
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Major code already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        
        Major existing = majorDao.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Major not found: " + id);
        }

        majorDao.delete(id);
    }

    private List<Major> filterMajors(List<Major> majors, String query) {
        if (query == null || query.isBlank()) {
            return majors;
        }
        String q = query.toLowerCase();
        return majors.stream()
                .filter(m -> contains(m.name(), q) || contains(m.code(), q)
                        || String.valueOf(m.yearsOfStudy()).contains(q))
                .toList();
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}

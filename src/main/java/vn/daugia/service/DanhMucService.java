package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import vn.daugia.dto.DanhMucForm;
import vn.daugia.entity.DanhMuc;
import vn.daugia.repo.DanhMucRepo;

import java.util.*;

@Service
public class DanhMucService {
    public record Node(DanhMuc dm, int level, String tenCha) {
        public String indent() {
            return "— ".repeat(Math.max(0, level)) + dm.getTenDM();
        }
    }

    private final DanhMucRepo repo;

    public DanhMucService(DanhMucRepo repo) {
        this.repo = repo;
    }

    public List<DanhMuc> findAll() {
        return repo.findAllByOrderByMaDMAsc();
    }

    public DanhMuc findById(Integer id) {
        return repo.findById(id).orElseThrow(() -> new BizException("Không tìm thấy danh mục."));
    }

    public List<Node> treeList() {
        List<DanhMuc> all = repo.findAllByOrderByMaDMAsc();
        Map<Integer, DanhMuc> byId = new HashMap<>();
        Map<Integer, List<DanhMuc>> children = new HashMap<>();
        for (DanhMuc d : all) {
            byId.put(d.getMaDM(), d);
            children.computeIfAbsent(d.getMaCha(), k -> new ArrayList<>()).add(d);
        }
        List<Node> out = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (DanhMuc root : children.getOrDefault(null, List.of())) {
            dfs(root, 0, byId, children, seen, out);
        }
        for (DanhMuc d : all) {
            if (!seen.contains(d.getMaDM())) {
                dfs(d, 0, byId, children, seen, out);
            }
        }
        return out;
    }

    private void dfs(DanhMuc d, int lvl, Map<Integer, DanhMuc> byId,
                     Map<Integer, List<DanhMuc>> children, Set<Integer> seen, List<Node> out) {
        if (!seen.add(d.getMaDM())) return;
        String tenCha = d.getMaCha() != null && byId.containsKey(d.getMaCha())
                ? byId.get(d.getMaCha()).getTenDM() : null;
        out.add(new Node(d, lvl, tenCha));
        for (DanhMuc ch : children.getOrDefault(d.getMaDM(), List.of())) {
            dfs(ch, lvl + 1, byId, children, seen, out);
        }
    }

    public Set<Integer> getDescendantIds(Integer rootId) {
        Set<Integer> res = new HashSet<>();
        if (rootId == null) return res;
        List<DanhMuc> all = repo.findAllByOrderByMaDMAsc();
        Map<Integer, List<Integer>> children = new HashMap<>();
        for (DanhMuc d : all) {
            if (d.getMaCha() != null) {
                children.computeIfAbsent(d.getMaCha(), k -> new ArrayList<>()).add(d.getMaDM());
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        q.add(rootId);
        res.add(rootId);
        while (!q.isEmpty()) {
            int cur = q.poll();
            for (Integer ch : children.getOrDefault(cur, List.of())) {
                if (res.add(ch)) q.add(ch);
            }
        }
        return res;
    }

    public void save(DanhMucForm f) {
        String ten = f.getTenDM().trim();
        Integer maCha = f.getMaCha();
        DanhMuc dm;
        if (f.getMaDM() == null) {
            if (repo.existsByTenDM(ten)) throw new BizException("Tên danh mục đã tồn tại.");
            dm = new DanhMuc();
        } else {
            dm = findById(f.getMaDM());
            if (repo.existsByTenDMAndMaDMNot(ten, f.getMaDM())) {
                throw new BizException("Tên danh mục đã tồn tại.");
            }
            if (maCha != null) {
                if (maCha.equals(dm.getMaDM())) {
                    throw new BizException("Danh mục cha không thể là chính nó.");
                }
                Set<Integer> desc = getDescendantIds(dm.getMaDM());
                if (desc.contains(maCha)) {
                    throw new BizException("Không thể chọn danh mục con làm danh mục cha (tạo vòng lặp).");
                }
            }
        }
        if (maCha != null && !repo.existsById(maCha)) {
            throw new BizException("Danh mục cha không tồn tại.");
        }
        dm.setTenDM(ten);
        dm.setMoTa(trimOrNull(f.getMoTa()));
        dm.setMaCha(maCha);
        try {
            repo.save(dm);
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}

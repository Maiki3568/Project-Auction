(function () {
  const root = document.getElementById('phien-app');
  if (!root) return;

  const id = root.dataset.id;
  let status = root.dataset.status;
  let bdMs = Date.parse(root.dataset.start);
  let ktMs = Date.parse(root.dataset.end);
  let offsetMs = Date.parse(root.dataset.now) - Date.now();

  const elBadge = document.getElementById('p-badge');
  const elGia = document.getElementById('p-gia');
  const elCd = document.getElementById('p-countdown');
  const elHist = document.getElementById('p-history');
  const elRes = document.getElementById('p-result');
  const elBidInput = document.getElementById('bid-input');
  const elBidBtn = document.getElementById('bid-btn');
  const elBidNote = document.getElementById('bid-note');
  const elRegForm = document.getElementById('reg-form');
  const elCocState = document.getElementById('p-coc-state');
  const daDangKyInit = root.dataset.reg === 'true';

  function fmtDur(ms) {
    if (ms <= 0) return '00:00:00';
    const s = Math.floor(ms / 1000);
    const d = Math.floor(s / 86400);
    const h = Math.floor((s % 86400) / 3600);
    const m = Math.floor((s % 3600) / 60);
    const sec = s % 60;
    const p = (n) => String(n).padStart(2, '0');
    return (d > 0 ? d + ' ngày ' : '') + p(h) + ':' + p(m) + ':' + p(sec);
  }

  function updateCountdown() {
    if (!elCd) return;
    const now = Date.now() + offsetMs;
    if (status === 'CHUA_DIEN_RA') {
      const rem = bdMs - now;
      elCd.textContent = rem > 0 ? ('Bắt đầu sau: ' + fmtDur(rem)) : 'Đang mở phiên...';
    } else if (status === 'DANG_DIEN_RA') {
      const rem = ktMs - now;
      elCd.textContent = rem > 0 ? ('Còn lại: ' + fmtDur(rem)) : 'Đang chốt phiên...';
    } else if (status === 'DA_KET_THUC') {
      elCd.textContent = 'Phiên đã kết thúc';
    } else {
      elCd.textContent = 'Phiên đã huỷ';
    }
  }

  function renderHistory(list) {
    if (!elHist) return;
    if (!list || list.length === 0) {
      elHist.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">Chưa có lượt đặt giá nào</td></tr>';
      return;
    }
    elHist.innerHTML = '';
    list.forEach((b) => {
      const tr = document.createElement('tr');
      if (b.cuaToi) tr.className = 'table-warning';
      const td1 = document.createElement('td');
      td1.textContent = b.nguoi;
      const td2 = document.createElement('td');
      td2.className = 'fw-semibold text-end';
      td2.textContent = b.soTienText;
      const td3 = document.createElement('td');
      td3.className = 'text-end text-muted small';
      td3.textContent = b.thoiDiem;
      tr.appendChild(td1);
      tr.appendChild(td2);
      tr.appendChild(td3);
      elHist.appendChild(tr);
    });
  }

  function renderResult(d) {
    if (!elRes) return;
    if (d.coKetQua) {
      elRes.classList.remove('d-none');
      elRes.innerHTML = '';
      const box = document.createElement('div');
      box.className = d.toiThang ? 'alert alert-success mb-0' : 'alert alert-secondary mb-0';
      const title = document.createElement('div');
      title.className = 'fw-bold';
      title.textContent = 'Kết quả phiên: ' + (d.tenNguoiThang || 'Không có người đặt giá');
      box.appendChild(title);
      if (d.giaChotText) {
        const p = document.createElement('div');
        p.textContent = 'Giá chốt: ' + d.giaChotText;
        box.appendChild(p);
      }
      elRes.appendChild(box);
    } else if (d.trangThai === 'DA_HUY') {
      elRes.classList.remove('d-none');
      elRes.innerHTML = '<div class="alert alert-danger mb-0">Phiên đấu giá đã bị huỷ. Toàn bộ tiền cọc đã được hoàn lại.</div>';
    } else {
      elRes.classList.add('d-none');
    }
  }

  function syncForms(d) {
    if (elRegForm && d.trangThai !== 'CHUA_DIEN_RA' && d.trangThai !== 'DANG_DIEN_RA') {
      elRegForm.classList.add('d-none');
    }
    if (elCocState && d.trangThaiCoc) {
      elCocState.textContent = d.trangThaiCoc;
      elCocState.className = 'badge ' + (d.trangThaiCoc === 'Đã hoàn cọc' ? 'bg-info text-dark'
        : d.trangThaiCoc === 'Đã thanh toán' ? 'bg-success' : 'bg-warning text-dark');
    }
    if (elBidBtn && elBidInput) {
      const canBid = d.trangThai === 'DANG_DIEN_RA' && d.daDangKy === true && d.daCoc === true;
      elBidBtn.disabled = !canBid;
      elBidInput.disabled = !canBid;
      if (elBidNote) {
        if (d.trangThai === 'CHUA_DIEN_RA') {
          elBidNote.textContent = 'Phiên chưa bắt đầu. Vui lòng chờ đến giờ mở phiên để đặt giá.';
        } else if (d.trangThai === 'DANG_DIEN_RA') {
          if (!d.daDangKy) {
            elBidNote.textContent = 'Vui lòng đăng nhập và đăng ký tham gia phiên để đặt giá.';
          } else if (!d.daCoc) {
            elBidNote.textContent = 'Tiền cọc chưa được xác nhận thanh toán. Bạn chưa thể đặt giá.';
          } else {
            elBidNote.textContent = 'Nhập giá cao hơn ' + d.giaHTText + ' để đặt giá.';
          }
        } else {
          elBidNote.textContent = 'Phiên không còn nhận đặt giá.';
        }
      }
    }
  }

  async function poll() {
    try {
      const res = await fetch('/api/phien/' + id, { cache: 'no-store' });
      if (!res.ok) return;
      const d = await res.json();
      status = d.trangThai;
      bdMs = Date.parse(d.batDauIso);
      ktMs = Date.parse(d.ketThucIso);
      offsetMs = Date.parse(d.serverNowIso) - Date.now();
      if (elBadge) {
        elBadge.textContent = d.tenTrangThai;
        elBadge.className = 'badge fs-6 ' + d.badgeClass;
      }
      if (elGia) elGia.textContent = d.giaHTText;
      renderHistory(d.lichSu);
      renderResult(d);
      syncForms(d);
      updateCountdown();
    } catch (_) {
      // ignore transient network error
    }
  }

  document.querySelectorAll('.thumb-mini').forEach((img) => {
    img.addEventListener('click', () => {
      const main = document.getElementById('main-img');
      if (main) main.src = img.src;
      document.querySelectorAll('.thumb-mini').forEach((i) => i.classList.remove('active'));
      img.classList.add('active');
    });
  });

  updateCountdown();
  setInterval(updateCountdown, 1000);
  setInterval(poll, 3000);
})();

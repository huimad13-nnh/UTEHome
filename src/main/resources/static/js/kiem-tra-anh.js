// BR-ANH1: báo lỗi ngay khi chọn ảnh, trình duyệt không cho gửi form. Server vẫn kiểm tra lại.
document.addEventListener('change', e => {
    const o = e.target;
    if (!o.matches('input[type=file]')) return;
    const ds = [...o.files];
    const toiDa = Number(o.dataset.soAnhToiDa || 1);
    let loi = '';
    if (ds.length > toiDa) loi = `Chỉ chọn được tối đa ${toiDa} ảnh`;
    else if (ds.some(f => !['image/jpeg', 'image/png', 'image/webp'].includes(f.type))) loi = 'Chỉ chấp nhận ảnh JPG, PNG hoặc WEBP';
    else if (ds.some(f => f.size > 5 * 1024 * 1024)) loi = 'Mỗi ảnh tối đa 5MB';
    o.setCustomValidity(loi);
    o.reportValidity();
});

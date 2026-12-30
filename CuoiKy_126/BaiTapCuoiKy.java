import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

// tạo interface
interface ITinhTien {
    double tinhThanhTien();
}

// dữ liệu ko hợp lệ
class DuLieuKhongHopLeException extends Exception {
    public DuLieuKhongHopLeException(String thongBao) {
        super(thongBao);
    }
}
class KhongTimThaySachException extends Exception {
    public KhongTimThaySachException(String maSach) {
        super("Khong tim thay sach co ma: " + maSach);
    }
}

// tạo lớp trừu tượng
abstract class Sach implements ITinhTien {
    private String maSach;
    private String tenSach;
    private String tacGia;
    private String nhaXuatBan;
    private int namXuatBan;
    private LocalDate ngayNhap;
    private double donGia;
    private int soLuong;

    protected Sach(String maSach, String tenSach, String tacGia, String nhaXuatBan,
                   int namXuatBan, LocalDate ngayNhap, double donGia, int soLuong)
            throws DuLieuKhongHopLeException {
        this.maSach = kiemTraChuoi(maSach, "Ma sach");
        setTenSach(tenSach);
        setTacGia(tacGia);
        setNhaXuatBan(nhaXuatBan);
        setNamXuatBan(namXuatBan);
        setNgayNhap(ngayNhap);
        setDonGia(donGia);
        setSoLuong(soLuong);
    }

    static String kiemTraChuoi(String giaTri, String tenTruong) throws DuLieuKhongHopLeException {
        if (giaTri == null || giaTri.trim().isEmpty()) {
            throw new DuLieuKhongHopLeException(tenTruong + " khong duoc de trong");
        }
        if (giaTri.contains(";")) {
            throw new DuLieuKhongHopLeException(tenTruong + " khong duoc chua dau ';'");
        }
        return giaTri.trim();
    }

    // lớp getter
    public String getMaSach() { return maSach; }
    public String getTenSach() { return tenSach; }
    public String getTacGia() { return tacGia; }
    public String getNhaXuatBan() { return nhaXuatBan; }
    public int getNamXuatBan() { return namXuatBan; }
    public LocalDate getNgayNhap() { return ngayNhap; }
    public double getDonGia() { return donGia; }
    public int getSoLuong() { return soLuong; }

    // lớp setter
    public void setMaSach(String maSach) throws DuLieuKhongHopLeException {
        this.maSach = kiemTraChuoi(maSach, "Ma sach");
    }

    public void setTenSach(String tenSach) throws DuLieuKhongHopLeException {
        this.tenSach = kiemTraChuoi(tenSach, "Ten sach");
    }

    public void setTacGia(String tacGia) throws DuLieuKhongHopLeException {
        this.tacGia = kiemTraChuoi(tacGia, "Tac gia");
    }

    public void setNhaXuatBan(String nhaXuatBan) throws DuLieuKhongHopLeException {
        this.nhaXuatBan = kiemTraChuoi(nhaXuatBan, "Nha xuat ban");
    }

    public void setNamXuatBan(int namXuatBan) throws DuLieuKhongHopLeException {
        int namHienTai = LocalDate.now().getYear();
        if (namXuatBan < 1900 || namXuatBan > namHienTai) {
            throw new DuLieuKhongHopLeException("Nam xuat ban phai tu 1900 den " + namHienTai);
        }
        if (ngayNhap != null && namXuatBan > ngayNhap.getYear()) {
            throw new DuLieuKhongHopLeException("Nam xuat ban khong duoc sau nam nhap sach");
        }
        this.namXuatBan = namXuatBan;
    }

    public void setNgayNhap(LocalDate ngayNhap) throws DuLieuKhongHopLeException {
        if (ngayNhap == null || ngayNhap.isAfter(LocalDate.now())) {
            throw new DuLieuKhongHopLeException("Ngay nhap khong duoc o tuong lai");
        }
        if (ngayNhap.getYear() < namXuatBan) {
            throw new DuLieuKhongHopLeException("Ngay nhap khong duoc truoc nam xuat ban");
        }
        this.ngayNhap = ngayNhap;
    }

    public void setDonGia(double donGia) throws DuLieuKhongHopLeException {
        if (!Double.isFinite(donGia) || donGia <= 0) {
            throw new DuLieuKhongHopLeException("Don gia phai lon hon 0");
        }
        this.donGia = donGia;
    }

    public void setSoLuong(int soLuong) throws DuLieuKhongHopLeException {
        if (soLuong < 0) {
            throw new DuLieuKhongHopLeException("So luong khong duoc am");
        }
        this.soLuong = soLuong;
    }

    // phân loại sách 
    public String phanLoaiGia() {
        if (donGia < 50000) return "Gia thap";
        if (donGia <= 100000) return "Gia trung binh";
        if (donGia <= 200000) return "Gia cao";
        return "Gia dac biet";
    }

    public String tinhTrangTonKho() {
        if (soLuong == 0) return "Het sach";
        if (soLuong <= 5) return "Sap het";
        if (soLuong <= 20) return "Con it";
        return "Con nhieu";
    }

    public abstract String loai();

    //
    public String toFileString() {
        return String.join(";", maSach, tenSach, tacGia, nhaXuatBan,
                String.valueOf(namXuatBan), ngayNhap.toString(),
                String.valueOf(donGia), String.valueOf(soLuong));
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] Ma: %s | Ten: %s | Tac gia: %s | NXB: %s | Nam XB: %d%n"
              + "    Ngay nhap: %d/%d/%d | Don gia: %,.0f (%s) | So luong: %d (%s)",
                loai(), maSach, tenSach, tacGia, nhaXuatBan, namXuatBan,
                ngayNhap.getDayOfMonth(), ngayNhap.getMonthValue(), ngayNhap.getYear(),
                donGia, phanLoaiGia(), soLuong, tinhTrangTonKho());
    }
}

// lớp sách giáo khoa
class SachGiaoKhoa extends Sach {
    private boolean moi;                    //true:mới----flase:cũ

    public SachGiaoKhoa(String maSach, String tenSach, String tacGia, String nhaXuatBan,
                        int namXuatBan, LocalDate ngayNhap, double donGia, int soLuong,
                        boolean moi) throws DuLieuKhongHopLeException {
        super(maSach, tenSach, tacGia, nhaXuatBan, namXuatBan, ngayNhap, donGia, soLuong);
        this.moi = moi;
    }

    public boolean isMoi() { return moi; }
    public void setMoi(boolean moi) { this.moi = moi; }

    @Override
    public double tinhThanhTien() {
        double thanhTien = getSoLuong() * getDonGia();
        return moi ? thanhTien : thanhTien * 0.5;
    }

    @Override
    public String loai() { return "Sach giao khoa"; }

    @Override
    public String toFileString() {
        return "GK;" + super.toFileString() + ";" + (moi ? "1" : "0");
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Tinh trang: %s | Thanh tien: %,.0f",
                moi ? "moi" : "cu", tinhThanhTien());
    }
}

// lớp sách tham khảo
class SachThamKhao extends Sach {
    private double thue;                      

    public SachThamKhao(String maSach, String tenSach, String tacGia, String nhaXuatBan,
                        int namXuatBan, LocalDate ngayNhap, double donGia, int soLuong,
                        double thue) throws DuLieuKhongHopLeException {
        super(maSach, tenSach, tacGia, nhaXuatBan, namXuatBan, ngayNhap, donGia, soLuong);
        setThue(thue);
    }

    public double getThue() { return thue; }

    public void setThue(double thue) throws DuLieuKhongHopLeException {
        if (!Double.isFinite(thue) || thue < 0) {
            throw new DuLieuKhongHopLeException("Thue khong duoc am");
        }
        this.thue = thue;
    }

    @Override
    public double tinhThanhTien() {
        return getSoLuong() * getDonGia() + thue;
    }

    @Override
    public String loai() { return "Sach tham khao"; }

    @Override
    public String toFileString() {
        return "TK;" + super.toFileString() + ";" + thue;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Thue: %,.0f | Thanh tien: %,.0f",
                thue, tinhThanhTien());
    }
}

// tạo danh sách sách
class DSSach {
    private ArrayList<Sach> ds = new ArrayList<>();

    public boolean rong() { return ds.isEmpty(); }
    public int kichThuoc() { return ds.size(); }

    public boolean tonTai(String ma) {
        for (Sach s : ds) {
            if (s.getMaSach().equalsIgnoreCase(ma)) return true;
        }
        return false;
    }

    public void them(Sach s) throws DuLieuKhongHopLeException {
        if (tonTai(s.getMaSach())) {
            throw new DuLieuKhongHopLeException("Ma sach da ton tai: " + s.getMaSach());
        }
        ds.add(s);
    }

    public Sach timTheoMa(String ma) throws KhongTimThaySachException {
        for (Sach s : ds) {
            if (s.getMaSach().equalsIgnoreCase(ma)) return s;
        }
        throw new KhongTimThaySachException(ma);
    }

    public ArrayList<Sach> timTheoTen(String tuKhoa) {
        ArrayList<Sach> ketQua = new ArrayList<>();
        for (Sach s : ds) {
            if (s.getTenSach().toLowerCase().contains(tuKhoa.toLowerCase())) ketQua.add(s);
        }
        return ketQua;
    }

    public void xoa(String ma) throws KhongTimThaySachException {
        ds.remove(timTheoMa(ma));
    }

//
    public void hienThi() {
        if (ds.isEmpty()) {
            System.out.println("Danh sach rong!");
            return;
        }
        for (Sach s : ds) System.out.println(s);
    }

    public double tongTien() {
        double tong = 0;
        for (Sach s : ds) tong += s.tinhThanhTien();
        return tong;
    }

    public double tongTienGiaoKhoa() {
        double tong = 0;
        for (Sach s : ds) {
            if (s instanceof SachGiaoKhoa) tong += s.tinhThanhTien();
        }
        return tong;
    }

    public double tongTienThamKhao() {
        double tong = 0;
        for (Sach s : ds) {
            if (s instanceof SachThamKhao) tong += s.tinhThanhTien();
        }
        return tong;
    }

    public int tongSoLuong() {
        int tong = 0;
        for (Sach s : ds) tong += s.getSoLuong();
        return tong;
    }

    public double trungBinhDonGiaThamKhao() throws DuLieuKhongHopLeException {
        double tong = 0;
        int dem = 0;
        for (Sach s : ds) {
            if (s instanceof SachThamKhao) {
                tong += s.getDonGia();
                dem++;
            }
        }
        if (dem == 0) throw new DuLieuKhongHopLeException("Khong co sach tham khao nao");
        return tong / dem;
    }

    public void xuatSGKTheoNXB(String nxb) {
        boolean coSach = false;
        for (Sach s : ds) {
            if (s instanceof SachGiaoKhoa && s.getNhaXuatBan().equalsIgnoreCase(nxb)) {
                System.out.println(s);
                coSach = true;
            }
        }
        if (!coSach) System.out.println("Khong co sach giao khoa cua NXB " + nxb);
    }

    // tạo ghi file
    public void ghiFile(String tenFile) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(tenFile))) {
            for (Sach s : ds) {
                bw.write(s.toFileString());
                bw.newLine();
            }
        }
    }

    // tạo đọc file
    public int docFile(String tenFile) throws IOException {
        ArrayList<Sach> cu = ds;
        ds = new ArrayList<>();
        int soLoi = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(tenFile))) {
            String dong;
            int stt = 0;
            while ((dong = br.readLine()) != null) {
                stt++;
                if (dong.trim().isEmpty()) continue;
                try {
                    them(taoTuDong(dong));
                } catch (DuLieuKhongHopLeException e) {
                    System.out.println("Bo qua dong " + stt + ": " + e.getMessage());
                    soLoi++;
                }
            }
        } catch (IOException e) {
            ds = cu;                    //đọc thất bại thì giữ nguyên ds cũ
            throw e;
        }
        return soLoi;
    }

    // định dạng: loai;ma;ten;tacGia;nxb;namXB;ngayNhap;donGia;soLuong;(moi|thue)
    private Sach taoTuDong(String dong) throws DuLieuKhongHopLeException {
        String[] t = dong.split(";", -1);
        if (t.length != 10) throw new DuLieuKhongHopLeException("Sai so truong du lieu");
        try {
            int nam = Integer.parseInt(t[5]);
            LocalDate ngay = LocalDate.parse(t[6]);
            double gia = Double.parseDouble(t[7]);
            int sl = Integer.parseInt(t[8]);
            if (t[0].equals("GK") && (t[9].equals("1") || t[9].equals("0"))) {
                return new SachGiaoKhoa(t[1], t[2], t[3], t[4], nam, ngay, gia, sl, t[9].equals("1"));
            }
            if (t[0].equals("TK")) {
                return new SachThamKhao(t[1], t[2], t[3], t[4], nam, ngay, gia, sl,
                        Double.parseDouble(t[9]));
            }
            throw new DuLieuKhongHopLeException("Loai sach hoac tinh trang khong hop le");
        } catch (NumberFormatException | DateTimeException e) {
            throw new DuLieuKhongHopLeException("So hoac ngay sai dinh dang");
        }
    }
}

// Chương Trình Chính
public class BaiTapCuoiKy {
    private static final String TEN_FILE = "SACH.TXT";
    private static final Scanner sc = new Scanner(System.in);
    private static final DSSach dsSach = new DSSach();
    private static boolean chuaLuu = false;             // có thay đổi khi chưa ghi file
    private static boolean fileCoLoi = false;           // file có dòng lỗi thì sao lưu trước khi ghi đè

    // Nhập dữ liệu
    static String nhapChuoi(String thongBao) {
        while (true) {
            System.out.print(thongBao);
            try {
                return Sach.kiemTraChuoi(sc.nextLine(), "Du lieu");
            } catch (DuLieuKhongHopLeException e) {
                System.out.println("  -> " + e.getMessage());
            }
        }
    }

    static int nhapSoNguyen(String thongBao) {
        while (true) {
            System.out.print(thongBao);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  -> Vui long nhap so nguyen hop le!");
            }
        }
    }

    static double nhapSoThuc(String thongBao) {
        while (true) {
            System.out.print(thongBao);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  -> Vui long nhap so hop le!");
            }
        }
    }

    static LocalDate nhapNgay(String thongBao) {
        while (true) {
            System.out.print(thongBao);
            String[] p = sc.nextLine().trim().split("[\\s/]+");
            try {
                if (p.length == 3) {
                    return LocalDate.of(Integer.parseInt(p[2]),
                            Integer.parseInt(p[1]), Integer.parseInt(p[0]));
                }
                System.out.println("  -> Nhap du ngay, thang, nam!");
            } catch (NumberFormatException | DateTimeException e) {
                System.out.println("  -> Ngay khong hop le!");
            }
        }
    }

    static boolean nhapTinhTrang() {
        while (true) {
            int chon = nhapSoNguyen("Tinh trang (1: moi, 0: cu): ");
            if (chon == 0 || chon == 1) return chon == 1;
            System.out.println("  -> Chi nhap 0 hoac 1!");
        }
    }

    // tạo các chức năng
    static void themSach() throws DuLieuKhongHopLeException {
        int loai = nhapSoNguyen("Loai sach (1: Giao khoa, 2: Tham khao): ");
        if (loai != 1 && loai != 2) {
            throw new DuLieuKhongHopLeException("Loai sach chi nhan 1 hoac 2");
        }
        String ma = nhapChuoi("Ma sach: ");
        if (dsSach.tonTai(ma)) {
            throw new DuLieuKhongHopLeException("Ma sach da ton tai: " + ma);
        }
        String ten = nhapChuoi("Ten sach: ");
        String tacGia = nhapChuoi("Tac gia: ");
        String nxb = nhapChuoi("Nha xuat ban: ");
        int nam = nhapSoNguyen("Nam xuat ban: ");
        LocalDate ngay = nhapNgay("Ngay nhap (ngay thang nam): ");
        double gia = nhapSoThuc("Don gia: ");
        int sl = nhapSoNguyen("So luong: ");

        if (loai == 1) {
            boolean moi = nhapTinhTrang();
            dsSach.them(new SachGiaoKhoa(ma, ten, tacGia, nxb, nam, ngay, gia, sl, moi));
        } else {
            double thue = nhapSoThuc("Thue (so tien): ");
            dsSach.them(new SachThamKhao(ma, ten, tacGia, nxb, nam, ngay, gia, sl, thue));
        }
        chuaLuu = true;
        System.out.println("Da them sach thanh cong!");
    }

    static void suaSach() throws KhongTimThaySachException, DuLieuKhongHopLeException {
        Sach s = dsSach.timTheoMa(nhapChuoi("Ma sach can sua: "));
        System.out.println(s);
        System.out.println("1.Ten  2.Tac gia  3.NXB  4.Nam XB  5.Ngay nhap  6.Don gia  7.So luong");
        System.out.println(s instanceof SachGiaoKhoa ? "8.Tinh trang" : "8.Thue");
        switch (nhapSoNguyen("Chon thong tin can sua: ")) {
            case 1: s.setTenSach(nhapChuoi("Ten moi: ")); break;
            case 2: s.setTacGia(nhapChuoi("Tac gia moi: ")); break;
            case 3: s.setNhaXuatBan(nhapChuoi("NXB moi: ")); break;
            case 4: s.setNamXuatBan(nhapSoNguyen("Nam XB moi: ")); break;
            case 5: s.setNgayNhap(nhapNgay("Ngay nhap moi (ngay thang nam): ")); break;
            case 6: s.setDonGia(nhapSoThuc("Don gia moi: ")); break;
            case 7: s.setSoLuong(nhapSoNguyen("So luong moi: ")); break;
            case 8:
                if (s instanceof SachGiaoKhoa) {
                    ((SachGiaoKhoa) s).setMoi(nhapTinhTrang());
                } else {
                    ((SachThamKhao) s).setThue(nhapSoThuc("Thue moi: "));
                }
                break;
            default:
                throw new DuLieuKhongHopLeException("Lua chon khong hop le");
        }
        chuaLuu = true;
        System.out.println("Da sua thanh cong!");
    }

    static void thongKe() {
        System.out.println("So dau sach            : " + dsSach.kichThuoc());
        System.out.println("Tong so luong          : " + dsSach.tongSoLuong());
        System.out.printf("Tong tien giao khoa    : %,.0f%n", dsSach.tongTienGiaoKhoa());
        System.out.printf("Tong tien tham khao    : %,.0f%n", dsSach.tongTienThamKhao());
        System.out.printf("Tong tien tat ca sach  : %,.0f%n", dsSach.tongTien());
    }

    static boolean ghiFile() {
        try {
            if (fileCoLoi) {
                Files.copy(new File(TEN_FILE).toPath(), new File(TEN_FILE + ".bak").toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Da sao luu file cu vao " + TEN_FILE + ".bak");
                fileCoLoi = false;
            }
            dsSach.ghiFile(TEN_FILE);
            chuaLuu = false;
            System.out.println("Da ghi " + dsSach.kichThuoc() + " sach vao " + TEN_FILE);
            return true;
        } catch (IOException e) {
            System.out.println("Loi ghi file: " + e.getMessage());
            return false;
        }
    }

    static void docFile() {
        try {
            fileCoLoi = dsSach.docFile(TEN_FILE) > 0;
            chuaLuu = false;
            System.out.println("Da doc " + dsSach.kichThuoc() + " sach tu " + TEN_FILE);
        } catch (IOException e) {
            System.out.println("Loi doc file: " + e.getMessage());
        }
    }

    static boolean dongY(String cauHoi) {
        return nhapChuoi(cauHoi + " (y/n): ").equalsIgnoreCase("y");
    }

    static void hienMenu() {
        System.out.println("\n========== QUAN LY THU VIEN ==========");
        System.out.println(" 1. Them sach");
        System.out.println(" 2. Hien thi danh sach");
        System.out.println(" 3. Sua sach");
        System.out.println(" 4. Xoa sach");
        System.out.println(" 5. Tim sach theo ma");
        System.out.println(" 6. Tim sach theo ten");
        System.out.println(" 7. Thong ke tong so luong, tong tien");
        System.out.println(" 8. Trung binh don gia sach tham khao");
        System.out.println(" 9. Xuat sach giao khoa theo NXB");
        System.out.println("10. Ghi file");
        System.out.println("11. Doc file");
        System.out.println(" 0. Thoat");
    }

    public static void main(String[] args) {
        if (new File(TEN_FILE).exists()) docFile();

        int chon;
        do {
            hienMenu();
            chon = nhapSoNguyen("Chon chuc nang: ");
            try {
                switch (chon) {
                    case 1: themSach(); break;
                    case 2: dsSach.hienThi(); break;
                    case 3: suaSach(); break;
                    case 4:
                        Sach s = dsSach.timTheoMa(nhapChuoi("Ma sach can xoa: "));
                        System.out.println(s);
                        if (dongY("Ban chac chan muon xoa?")) {
                            dsSach.xoa(s.getMaSach());
                            chuaLuu = true;
                            System.out.println("Da xoa!");
                        }
                        break;
                    case 5:
                        System.out.println(dsSach.timTheoMa(nhapChuoi("Ma sach: ")));
                        break;
                    case 6:
                        ArrayList<Sach> ketQua = dsSach.timTheoTen(nhapChuoi("Tu khoa: "));
                        if (ketQua.isEmpty()) System.out.println("Khong tim thay sach phu hop!");
                        for (Sach sach : ketQua) System.out.println(sach);
                        break;
                    case 7: thongKe(); break;
                    case 8:
                        System.out.printf("Trung binh don gia sach tham khao: %,.2f%n",
                                dsSach.trungBinhDonGiaThamKhao());
                        break;
                    case 9: dsSach.xuatSGKTheoNXB(nhapChuoi("Nha xuat ban: ")); break;
                    case 10: ghiFile(); break;
                    case 11:
                        if (!chuaLuu || dongY("Thay doi chua luu se mat. Van doc file?")) docFile();
                        break;
                    case 0:
                        // Ghi that bai thi khong thoat de khoi mat du lieu
                        if (chuaLuu && dongY("Luu thay doi truoc khi thoat?") && !ghiFile()) {
                            chon = -1;
                        } else {
                            System.out.println("Tam biet!");
                        }
                        break;
                    default:
                        System.out.println("Lua chon khong hop le!");
                }
            } catch (DuLieuKhongHopLeException | KhongTimThaySachException e) {
                System.out.println("Loi: " + e.getMessage());
            }
        } while (chon != 0);
    }
}

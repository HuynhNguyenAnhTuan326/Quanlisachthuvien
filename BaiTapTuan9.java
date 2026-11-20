import java.util.ArrayList;
import java.util.Scanner;

public class BaiTapTuan9 {


    // ===== Lop Ngay =====
    static class Ngay {
        private int ngay, thang, nam;

        public Ngay() {
            this.ngay = 1;
            this.thang = 1;
            this.nam = 2000;
        }

        public void nhap(Scanner sc) {
            System.out.print("  Ngay nhap (ngay thang nam): ");
            String[] p = sc.nextLine().trim().split("\\s+");
            ngay = Integer.parseInt(p[0]);
            thang = Integer.parseInt(p[1]);
            nam = Integer.parseInt(p[2]);
        }

        @Override
        public String toString() {
            return ngay + "/" + thang + "/" + nam;
        }
    }

    // ===== Lop co so: Sach =====
    static abstract class Sach {
        protected String maSach;
        protected Ngay ngayNhap;
        protected double donGia;
        protected int soLuong;
        protected String nhaXuatBan;

        public Sach() {
            ngayNhap = new Ngay();
        }

        public void nhap(Scanner sc) {
            System.out.print("  Ma sach: ");
            maSach = sc.nextLine().trim();
            ngayNhap.nhap(sc);
            System.out.print("  Don gia: ");
            donGia = Double.parseDouble(sc.nextLine().trim());
            System.out.print("  So luong: ");
            soLuong = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Nha xuat ban: ");
            nhaXuatBan = sc.nextLine().trim();
        }

        public void xuat() {
            System.out.printf("Ma sach: %s | Ngay nhap: %s | Don gia: %.0f | So luong: %d | NXB: %s",
                    maSach, ngayNhap, donGia, soLuong, nhaXuatBan);
        }

        public abstract double thanhTien();

        public abstract String loai();

        public double getDonGia() {
            return donGia;
        }

        public String getNhaXuatBan() {
            return nhaXuatBan;
        }
    }

    // ===== Sach giao khoa =====
    static class SachGiaoKhoa extends Sach {
        private boolean moi; // true: moi, false: cu

        @Override
        public void nhap(Scanner sc) {
            super.nhap(sc);
            System.out.print("  Tinh trang (1: moi, 0: cu): ");
            moi = sc.nextLine().trim().equals("1");
        }

        @Override
        public void xuat() {
            super.xuat();
            System.out.printf(" | Tinh trang: %s | Thanh tien: %.0f%n", moi ? "moi" : "cu", thanhTien());
        }

        @Override
        public double thanhTien() {
            if (moi) {
                return soLuong * donGia;
            }
            return soLuong * donGia * 0.5;
        }

        @Override
        public String loai() {
            return "Sach giao khoa";
        }
    }

    // ===== Sach tham khao =====
    static class SachThamKhao extends Sach {
        private double thue;

        @Override
        public void nhap(Scanner sc) {
            super.nhap(sc);
            System.out.print("  Thue: ");
            thue = Double.parseDouble(sc.nextLine().trim());
        }

        @Override
        public void xuat() {
            super.xuat();
            System.out.printf(" | Thue: %.0f | Thanh tien: %.0f%n", thue, thanhTien());
        }

        @Override
        public double thanhTien() {
            return soLuong * donGia + thue;
        }

        @Override
        public String loai() {
            return "Sach tham khao";
        }
    }

    // ===== Chuong trinh chinh =====


    static void nhapDanhSach(ArrayList<Sach> ds, Scanner sc) {
        System.out.print("Nhap so luong sach: ");
        int n = Integer.parseInt(sc.nextLine().trim());
        for (int i = 0; i < n; i++) {
            System.out.print("\nSach thu " + (i + 1) + " (1: Giao khoa, 2: Tham khao): ");
            int chon = Integer.parseInt(sc.nextLine().trim());
            Sach s = (chon == 1) ? new SachGiaoKhoa() : new SachThamKhao();
            s.nhap(sc);
            ds.add(s);
        }
    }

    static void xuatDanhSach(ArrayList<Sach> ds) {
        if (ds.isEmpty()) {
            System.out.println("Danh sach rong!");
            return;
        }
        for (int i = 0; i < ds.size(); i++) {
            System.out.print((i + 1) + ". [" + ds.get(i).loai() + "] ");
            ds.get(i).xuat();
        }
    }

    static void tongThanhTienTungLoai(ArrayList<Sach> ds) {
        double tongGK = 0, tongTK = 0;
        for (Sach s : ds) {
            if (s instanceof SachGiaoKhoa) {
                tongGK += s.thanhTien();
            } else {
                tongTK += s.thanhTien();
            }
        }
        System.out.printf("Tong thanh tien sach giao khoa: %.0f%n", tongGK);
        System.out.printf("Tong thanh tien sach tham khao: %.0f%n", tongTK);
    }

    static void trungBinhDonGiaThamKhao(ArrayList<Sach> ds) {
        double tong = 0;
        int dem = 0;
        for (Sach s : ds) {
            if (s instanceof SachThamKhao) {
                tong += s.getDonGia();
                dem++;
            }
        }
        if (dem == 0) {
            System.out.println("Khong co sach tham khao nao.");
        } else {
            System.out.printf("Trung binh cong don gia sach tham khao: %.2f%n", tong / dem);
        }
    }

    static void xuatSGKCuaNXB(ArrayList<Sach> ds, String nxb) {
        boolean coSach = false;
        for (Sach s : ds) {
            if (s instanceof SachGiaoKhoa && s.getNhaXuatBan().equalsIgnoreCase(nxb)) {
                s.xuat();
                coSach = true;
            }
        }
        if (!coSach) {
            System.out.println("Khong co sach giao khoa cua NXB " + nxb);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Sach> ds = new ArrayList<>();
        int chon;
        do {
            System.out.println("\n===== QUAN LY SACH THU VIEN =====");
            System.out.println("1. Nhap danh sach sach");
            System.out.println("2. Xuat danh sach sach");
            System.out.println("3. Tong thanh tien tung loai");
            System.out.println("4. Trung binh cong don gia sach tham khao");
            System.out.println("5. Xuat sach giao khoa cua nha xuat ban X");
            System.out.println("0. Thoat");
            System.out.print("Chon: ");
            chon = Integer.parseInt(sc.nextLine().trim());

            switch (chon) {
                case 1:
                    nhapDanhSach(ds, sc);
                    break;
                case 2:
                    xuatDanhSach(ds);
                    break;
                case 3:
                    tongThanhTienTungLoai(ds);
                    break;
                case 4:
                    trungBinhDonGiaThamKhao(ds);
                    break;
                case 5:
                    System.out.print("Nhap ten nha xuat ban X: ");
                    xuatSGKCuaNXB(ds, sc.nextLine().trim());
                    break;
                case 0:
                    System.out.println("Tam biet!");
                    break;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        } while (chon != 0);
        sc.close();
    }
}

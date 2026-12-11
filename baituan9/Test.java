import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Test
{
    static Scanner scanner = new Scanner(System.in);

    // File lưu dữ liệu (nằm trong thư mục đang chạy chương trình)
    static final String FILE_DU_LIEU = "dssach_tuan11.txt";

    // Đối tượng quản lý danh sách (tạo trong main)
    static DSSach ds;

    // Các hàm nhập an toàn

    static String docChuoi(String thongBao)
    {
        String s;
        do
        {
            System.out.print(thongBao);
            // Đổi dấu | thành / vì | được dùng để ngăn cách thông tin khi lưu file
            s = scanner.nextLine().trim().replace("|", "/");
            if (s.isEmpty())
            {
                System.out.println("  -> Không được để trống, nhập lại!");
            }
        }
        while (s.isEmpty());
        return s;
    }

    static int docSoNguyen(String thongBao)
    {
        while (true)
        {
            System.out.print(thongBao);
            try
            {
                return Integer.parseInt(scanner.nextLine().trim());
            }
            catch (NumberFormatException e)
            {
                System.out.println("  -> Vui lòng nhập một số nguyên!");
            }
        }
    }

    static double docSoThuc(String thongBao)
    {
        while (true)
        {
            System.out.print(thongBao);
            try
            {
                return Double.parseDouble(scanner.nextLine().trim());
            }
            catch (NumberFormatException e)
            {
                System.out.println("  -> Vui lòng nhập một số (dùng dấu chấm, ví dụ 85000.5)!");
            }
        }
    }

    // Nhập ngày nhập (ngày, tháng, năm), lặp lại đến khi là ngày hợp lệ
    // Trả về mảng 3 phần tử: [0] là ngày, [1] là tháng, [2] là năm
    static int[] docNgayNhap()
    {
        int ngay;
        int thang;
        int nam;
        do
        {
            ngay = docSoNguyen("Nhập ngày nhập - ngày: ");
            thang = docSoNguyen("Nhập ngày nhập - tháng: ");
            nam = docSoNguyen("Nhập ngày nhập - năm: ");
            if (!Sach.ngayHopLe(ngay, thang, nam))
            {
                System.out.println("  -> Ngày nhập không hợp lệ, nhập lại cả ngày, tháng, năm!");
            }
        }
        while (!Sach.ngayHopLe(ngay, thang, nam));
        return new int[] {ngay, thang, nam};
    }

    static double docDonGia()
    {
        double donGia;
        do
        {
            donGia = docSoThuc("Nhập đơn giá (> 0): ");
            if (!Sach.donGiaHopLe(donGia))
            {
                System.out.println("  -> Đơn giá phải lớn hơn 0!");
            }
        }
        while (!Sach.donGiaHopLe(donGia));
        return donGia;
    }

    static int docSoLuong()
    {
        int soLuong;
        do
        {
            soLuong = docSoNguyen("Nhập số lượng (>= 0): ");
            if (!Sach.soLuongHopLe(soLuong))
            {
                System.out.println("  -> Số lượng không được âm!");
            }
        }
        while (!Sach.soLuongHopLe(soLuong));
        return soLuong;
    }

    // Nhập thuế của sách tham khảo
    static double docThue()
    {
        double thue;
        do
        {
            thue = docSoThuc("Nhập thuế (số tiền, >= 0): ");
            if (!SachThamKhao.thueHopLe(thue))
            {
                System.out.println("  -> Thuế không được âm!");
            }
        }
        while (!SachThamKhao.thueHopLe(thue));
        return thue;
    }

    // Nhập tình trạng mới hoặc cũ của sách giáo khoa, trả về chữ "Mới" hoặc "Cũ"
    static String docTinhTrangMoiCu()
    {
        int chon;
        do
        {
            chon = docSoNguyen("Nhập tình trạng (1: Mới, 2: Cũ): ");
            if (chon != 1 && chon != 2)
            {
                System.out.println("  -> Chỉ nhập 1 hoặc 2!");
            }
        }
        while (chon != 1 && chon != 2);

        if (chon == 1)
        {
            return SachGiaoKhoa.MOI;
        }
        else
        {
            return SachGiaoKhoa.CU;
        }
    }

    // Nhập mã mới, không được trùng với sách đã có
    static String nhapMaMoi()
    {
        String ma;
        do
        {
            ma = docChuoi("Nhập mã sách: ");
            if (ds.timViTri(ma) != -1)
            {
                System.out.println("  -> Mã sách đã tồn tại, nhập mã khác!");
            }
        }
        while (ds.timViTri(ma) != -1);
        return ma;
    }

    // Nhập thông tin rồi tạo một đối tượng SachGiaoKhoa (mã đã có sẵn)
    static SachGiaoKhoa nhapGiaoKhoa(String ma)
    {
        int[] ngayNhap = docNgayNhap();
        double donGia = docDonGia();
        int soLuong = docSoLuong();
        String nhaXuatBan = docChuoi("Nhập nhà xuất bản: ");
        String tinhTrangMoiCu = docTinhTrangMoiCu();
        return new SachGiaoKhoa(ma, ngayNhap[0], ngayNhap[1], ngayNhap[2], donGia, soLuong,
                nhaXuatBan, tinhTrangMoiCu);
    }

    // Nhập thông tin rồi tạo một đối tượng SachThamKhao (mã đã có sẵn)
    static SachThamKhao nhapThamKhao(String ma)
    {
        int[] ngayNhap = docNgayNhap();
        double donGia = docDonGia();
        int soLuong = docSoLuong();
        String nhaXuatBan = docChuoi("Nhập nhà xuất bản: ");
        double thue = docThue();
        return new SachThamKhao(ma, ngayNhap[0], ngayNhap[1], ngayNhap[2], donGia, soLuong,
                nhaXuatBan, thue);
    }

    // Tạo dữ liệu mẫu ở lần chạy đầu tiên để khỏi phải nhập tay
    // Dùng cả ba phiên bản themSach() để minh họa nạp chồng phương thức
    static void taoDuLieuMau()
    {
        // Phiên bản 1: thêm đối tượng đã tạo sẵn
        ds.themSach(new SachGiaoKhoa("GK01", 5, 9, 2026, 85000, 10, "Giáo dục", "Mới"));

        // Phiên bản 3: thông tin cơ bản và tinhTrangMoiCu (tham số cuối là chữ)
        ds.themSach("GK02", 12, 8, 2025, 60000, 20, "Kim Đồng", "Cũ");
        ds.themSach("GK03", 20, 10, 2026, 95000, 15, "Giáo dục", "Mới");
        ds.themSach("GK04", 3, 1, 2026, 70000, 8, "Kim Đồng", "Cũ");
        ds.themSach("GK05", 2, 3, 2026, 110000, 5, "Giáo dục", "Cũ");

        // Phiên bản 2: thông tin cơ bản và thue (tham số cuối là số)
        ds.themSach("TK01", 15, 2, 2026, 150000, 6, "Trẻ", 30000);
        ds.themSach("TK02", 8, 4, 2026, 220000, 4, "Giáo dục", 50000);
        ds.themSach("TK03", 25, 6, 2026, 99000, 12, "Kim Đồng", 15000);
    }

    // Các chức năng của menu

    // 1. Phiên bản 1: thêm một đối tượng Sach đã được tạo sẵn
    // Đối tượng được tạo ra trước (ở đây từ thông tin người dùng nhập), rồi mới đưa vào themSach()
    static void themSachCoSan()
    {
        int loai;
        do
        {
            loai = docSoNguyen("Chọn loại sách (1: Sách giáo khoa, 2: Sách tham khảo): ");
            if (loai != 1 && loai != 2)
            {
                System.out.println("  -> Chỉ nhập 1 hoặc 2!");
            }
        }
        while (loai != 1 && loai != 2);

        String ma = nhapMaMoi();
        Sach sach;
        if (loai == 1)
        {
            sach = nhapGiaoKhoa(ma);
        }
        else
        {
            sach = nhapThamKhao(ma);
        }

        if (ds.themSach(sach))
        {
            System.out.println("Đã thêm sách. Hiện có " + ds.soLuongSach() + " cuốn.");
        }
        else
        {
            System.out.println("Không thêm được vì mã sách đã tồn tại!");
        }
    }

    // 2. Phiên bản 2: tạo và thêm một SachThamKhao từ thông tin cơ bản và thuế
    static void themSachThamKhao()
    {
        String ma = nhapMaMoi();
        int[] ngayNhap = docNgayNhap();
        double donGia = docDonGia();
        int soLuong = docSoLuong();
        String nhaXuatBan = docChuoi("Nhập nhà xuất bản: ");
        double thue = docThue();

        // Tham số cuối là số (double) nên Java chọn phiên bản 2
        if (ds.themSach(ma, ngayNhap[0], ngayNhap[1], ngayNhap[2], donGia, soLuong, nhaXuatBan, thue))
        {
            System.out.println("Đã thêm sách tham khảo. Hiện có " + ds.soLuongSach() + " cuốn.");
        }
        else
        {
            System.out.println("Không thêm được vì mã sách đã tồn tại!");
        }
    }

    // 3. Phiên bản 3: tạo và thêm một SachGiaoKhoa từ thông tin cơ bản và tình trạng mới hoặc cũ
    static void themSachGiaoKhoa()
    {
        String ma = nhapMaMoi();
        int[] ngayNhap = docNgayNhap();
        double donGia = docDonGia();
        int soLuong = docSoLuong();
        String nhaXuatBan = docChuoi("Nhập nhà xuất bản: ");
        String tinhTrangMoiCu = docTinhTrangMoiCu();

        // Tham số cuối là chữ (String) nên Java chọn phiên bản 3
        if (ds.themSach(ma, ngayNhap[0], ngayNhap[1], ngayNhap[2], donGia, soLuong, nhaXuatBan, tinhTrangMoiCu))
        {
            System.out.println("Đã thêm sách giáo khoa. Hiện có " + ds.soLuongSach() + " cuốn.");
        }
        else
        {
            System.out.println("Không thêm được vì mã sách đã tồn tại!");
        }
    }

    // 5. Xóa sách
    static void xoaSach()
    {
        if (ds.laRong())
        {
            System.out.println("Thư viện chưa có sách nào.");
            return;
        }
        String ma = docChuoi("Nhập mã sách cần xóa: ");
        Sach s = ds.timTheoMa(ma);
        if (s == null)
        {
            System.out.println("Không tìm thấy sách có mã \"" + ma + "\".");
            return;
        }
        s.hienThiThongTin();
        String xacNhan = docChuoi("Bạn chắc chắn muốn xóa? (c: có, k: không): ");
        if (xacNhan.equalsIgnoreCase("c"))
        {
            ds.xoa(ma);
            System.out.println("Đã xóa sách.");
        }
        else
        {
            System.out.println("Đã hủy xóa.");
        }
    }

    // 6. Cập nhật sách (giữ nguyên mã và loại sách, nhập lại các thông tin còn lại)
    static void capNhatSach()
    {
        if (ds.laRong())
        {
            System.out.println("Thư viện chưa có sách nào.");
            return;
        }
        String ma = docChuoi("Nhập mã sách cần cập nhật: ");
        Sach cu = ds.timTheoMa(ma);
        if (cu == null)
        {
            System.out.println("Không tìm thấy sách có mã \"" + ma + "\".");
            return;
        }
        System.out.println("Thông tin hiện tại:");
        cu.hienThiThongTin();
        System.out.println("Nhập thông tin mới (giữ nguyên mã sách và loại sách):");

        Sach moi;
        if (cu instanceof SachGiaoKhoa)
        {
            moi = nhapGiaoKhoa(cu.getMaSach());
        }
        else
        {
            moi = nhapThamKhao(cu.getMaSach());
        }
        ds.capNhat(ma, moi);
        System.out.println("Đã cập nhật sách.");
    }

    // 8. Yêu cầu 3: tính tổng tiền của tất cả các cuốn sách trong thư viện
    static void tinhTongTien()
    {
        if (ds.laRong())
        {
            System.out.println("Thư viện chưa có sách nào.");
            return;
        }
        double tong = ds.tinhTongTien();
        System.out.println("Số cuốn sách trong thư viện : " + ds.soLuongSach());
        System.out.println("Tổng tiền của tất cả sách   : " + Sach.dinhDangTien(tong));
    }

    public static void main(String[] args)
    {
        // Kiểm tra trước xem đã có file dữ liệu chưa, rồi mới tạo DSSach (DSSach tự đọc file nếu có)
        boolean chuaCoFile = !Files.exists(Paths.get(FILE_DU_LIEU));
        ds = new DSSach(FILE_DU_LIEU);
        if (chuaCoFile)
        {
            taoDuLieuMau();
        }
        System.out.println("Hiện có " + ds.soLuongSach() + " cuốn sách trong thư viện.");

        int chon;
        do
        {
            System.out.println();
            System.out.println("BÀI THỰC HÀNH TUẦN 11: TÍNH ĐA HÌNH");
            System.out.println("1. Thêm sách (đối tượng Sach tạo sẵn)");
            System.out.println("2. Thêm sách tham khảo (thông tin cơ bản và thuế)");
            System.out.println("3. Thêm sách giáo khoa (thông tin cơ bản và tình trạng mới/cũ)");
            System.out.println("4. Hiển thị danh sách sách");
            System.out.println("5. Xóa sách");
            System.out.println("6. Cập nhật sách");
            System.out.println("7. Thống kê theo loại sách");
            System.out.println("8. Tính tổng tiền của tất cả sách");
            System.out.println("0. Thoát");
            chon = docSoNguyen("Mời bạn chọn: ");

            switch (chon)
            {
                case 1:
                    themSachCoSan();
                    break;
                case 2:
                    themSachThamKhao();
                    break;
                case 3:
                    themSachGiaoKhoa();
                    break;
                case 4:
                    ds.hienThiTatCa();
                    break;
                case 5:
                    xoaSach();
                    break;
                case 6:
                    capNhatSach();
                    break;
                case 7:
                    ds.thongKeTheoLoai();
                    break;
                case 8:
                    tinhTongTien();
                    break;
                case 0:
                    System.out.println("Đã thoát chương trình. Tạm biệt!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn lại!");
                    break;
            }
        }
        while (chon != 0);

        scanner.close();
    }
}
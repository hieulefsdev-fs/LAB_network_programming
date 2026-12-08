package vn.edu.dau.exam.common.dto;

/** Thông báo gửi tới một tài khoản. */
public record TbDto(int thongBaoId, String tieuDe, String noiDung, boolean daDoc, String thoiDiem) {}
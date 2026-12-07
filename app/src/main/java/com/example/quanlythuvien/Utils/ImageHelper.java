package com.example.quanlythuvien.Utils;

import android.content.Context;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;

import com.example.quanlythuvien.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Hỗ trợ lưu ảnh bìa vào bộ nhớ nội bộ của ứng dụng để không bị mất quyền truy cập URI
 * khi đăng xuất/đăng nhập lại hoặc khởi động lại ứng dụng.
 */
public final class ImageHelper {
    private static final String COVER_DIR_NAME = "book_covers";

    private ImageHelper() {
        // Ngăn khởi tạo instance vì lớp chỉ chứa các hàm tiện ích static
    }

    /**
     * Sao chép ảnh từ URI nguồn vào thư mục nội bộ của ứng dụng và trả về chuỗi file:// URI.
     */
    public static String saveBookCover(Context context, Uri sourceUri) {
        if (context == null || sourceUri == null) {
            return null;
        }

        // Tạo thư mục nội bộ app/files/book_covers nếu chưa có
        File coverDir = new File(context.getFilesDir(), COVER_DIR_NAME);
        if (!coverDir.exists() && !coverDir.mkdirs()) {
            return null;
        }

        // Tạo tên file ngẫu nhiên để tránh ghi đè ảnh bìa của các sách khác
        String extension = resolveExtension(context, sourceUri);
        File destFile = new File(coverDir, "sach_" + UUID.randomUUID() + "." + extension);

        // Đọc stream từ URI nguồn (thường là content:// tạm thời) và chép sang bộ nhớ nội bộ
        try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
             OutputStream out = new FileOutputStream(destFile)) {
            if (in == null) {
                return null;
            }
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
            return Uri.fromFile(destFile).toString();
        } catch (Exception e) {
            // Dọn file tạo dở nếu quá trình sao chép gặp lỗi
            if (destFile.exists()) {
                destFile.delete();
            }
            return null;
        }
    }

    /**
     * Xóa file ảnh cũ nếu ảnh nằm trong thư mục book_covers nội bộ của ứng dụng.
     */
    public static void deleteInternalCover(Context context, String imagePath) {
        if (context == null || imagePath == null || !imagePath.startsWith("file://")) {
            return;
        }
        String filePath = Uri.parse(imagePath).getPath();
        if (filePath == null) {
            return;
        }
        try {
            File target = new File(filePath);
            File coverDir = new File(context.getFilesDir(), COVER_DIR_NAME);
            // Chỉ xóa khi file nằm đúng trong thư mục book_covers để tránh xóa nhầm file khác
            if (target.exists() && target.getParentFile() != null
                    && target.getParentFile().getCanonicalPath().equals(coverDir.getCanonicalPath())) {
                target.delete();
            }
        } catch (Exception ignored) {
            // Bỏ qua nếu không thể kiểm tra đường dẫn hoặc xóa file cũ
        }
    }

    /**
     * Hiển thị ảnh bìa lên ImageView một cách an toàn, quay về ảnh mặc định nếu URI không hợp lệ.
     */
    public static void loadBookCover(Context context, ImageView imageView, String hinhAnh) {
        if (imageView == null) {
            return;
        }
        if (context == null || hinhAnh == null || hinhAnh.trim().isEmpty()) {
            imageView.setImageResource(R.drawable.ic_menu_book);
            return;
        }

        try {
            if (hinhAnh.startsWith("file://")) {
                // Trường hợp 1: Ảnh đã được lưu trong bộ nhớ nội bộ của ứng dụng
                String filePath = Uri.parse(hinhAnh).getPath();
                if (filePath != null) {
                    File file = new File(filePath);
                    if (file.exists() && file.length() > 0) {
                        imageView.setImageURI(Uri.fromFile(file));
                        return;
                    }
                }
                imageView.setImageResource(R.drawable.ic_menu_book);
            } else if (hinhAnh.startsWith("content://")) {
                // Trường hợp 2: URI content từ nhà cung cấp khác; thử mở stream để kiểm tra còn quyền đọc
                Uri uri = Uri.parse(hinhAnh);
                try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
                    if (stream != null) {
                        imageView.setImageURI(uri);
                        return;
                    }
                }
                imageView.setImageResource(R.drawable.ic_menu_book);
            } else {
                // Trường hợp 3: Tên tài nguyên drawable (ví dụ dữ liệu mẫu)
                int resId = context.getResources().getIdentifier(hinhAnh, "drawable", context.getPackageName());
                imageView.setImageResource(resId != 0 ? resId : R.drawable.ic_menu_book);
            }
        } catch (Exception e) {
            // Quay về ảnh mặc định nếu URI lỗi hoặc bị thu hồi quyền truy cập
            imageView.setImageResource(R.drawable.ic_menu_book);
        }
    }

    /**
     * Suy ra phần mở rộng file ảnh (png, jpg, webp...) từ MIME type của URI; mặc định trả về "jpg".
     */
    private static String resolveExtension(Context context, Uri uri) {
        String mimeType = context.getContentResolver().getType(uri);
        if (mimeType != null) {
            String ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType);
            if (ext != null && !ext.trim().isEmpty()) {
                return ext;
            }
        }
        return "jpg";
    }
}

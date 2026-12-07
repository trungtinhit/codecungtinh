package com.example.quanlythuvien.Utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import com.example.quanlythuvien.R;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Tiện ích chuẩn hóa từ khóa tiếng Việt và gắn sự kiện cho thanh tìm kiếm dùng chung.
 */
public final class SearchHelper {

    public interface OnQueryChangeListener {
        void onQueryChanged(String query);
    }

    private SearchHelper() {
        // Ngăn khởi tạo instance vì lớp chỉ chứa các hàm tiện ích static
    }

    /**
     * Gắn gợi ý (hint), lắng nghe thay đổi văn bản và xử lý nút xóa cho thanh tìm kiếm dùng chung.
     */
    public static void setupSearchBar(View rootView, String hint, OnQueryChangeListener listener) {
        if (rootView == null) {
            return;
        }
        EditText edtSearch = rootView.findViewById(R.id.edtSearch);
        ImageView btnClear = rootView.findViewById(R.id.btnClearSearch);
        if (edtSearch == null) {
            return;
        }

        edtSearch.setHint(hint);
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s != null ? s.toString() : "";
                // Chỉ hiện nút X xóa nhanh khi ô tìm kiếm đang có nội dung
                if (btnClear != null) {
                    btnClear.setVisibility(text.trim().isEmpty() ? View.GONE : View.VISIBLE);
                }
                if (listener != null) {
                    listener.onQueryChanged(text);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (btnClear != null) {
            // Xóa trắng ô nhập; TextWatcher ở trên sẽ tự động kích hoạt lọc lại danh sách
            btnClear.setOnClickListener(v -> edtSearch.setText(""));
        }
    }

    /**
     * Chuẩn hóa chuỗi: bỏ khoảng trắng hai đầu, bỏ dấu tiếng Việt (kể cả đ/Đ) và chuyển sang chữ thường.
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        // Tách ký tự có dấu thành ký tự gốc + dấu tổ hợp (NFD) để xóa dấu bằng regex
        String decomposed = Normalizer.normalize(input.trim(), Normalizer.Form.NFD);
        return decomposed
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                // Chuẩn NFD không tách chữ đ/Đ nên cần thay thế thủ công sang d/D
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }

    /**
     * Kiểm tra từ khóa đã chuẩn hóa có xuất hiện trong ít nhất một trường dữ liệu hay không.
     */
    public static boolean matchesQuery(String normalizedQuery, String... fields) {
        // Từ khóa rỗng thì khớp mọi phần tử (hiển thị toàn bộ danh sách)
        if (normalizedQuery == null || normalizedQuery.isEmpty()) {
            return true;
        }
        if (fields == null) {
            return false;
        }
        for (String field : fields) {
            if (field != null && normalize(field).contains(normalizedQuery)) {
                return true;
            }
        }
        return false;
    }
}

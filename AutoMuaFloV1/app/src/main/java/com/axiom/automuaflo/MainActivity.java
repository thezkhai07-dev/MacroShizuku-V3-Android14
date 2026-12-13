package com.axiom.automuaflo;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_SCREENSHOT = 42;
    private static final int PICK_VIDEO = 43;
    private Uri selectedVideoUri;
    private static final int TARGET_W = 2400;
    private static final int TARGET_H = 1080;
    private EditText stepsInput;
    private ImageView screenshotView;
    private TextView analysisStatus;
    private TextView coordinateResults;
    private Bitmap sourceBitmap;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF650000);
        getWindow().setNavigationBarColor(0xFF260000);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(22));
        page.setBackgroundColor(0xFF171313);

        TextView title = text("AUTO MÚA FLO V2", 25, 0xFFFF4545, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title, params(-1, -2, 0, 0, 0, 8));
        TextView intro = text("BỘ PHÂN TÍCH HÌNH ẢNH OFFLINE • BẢN THỬ NGHIỆM", 12, 0xFFFFC4C4, true);
        intro.setGravity(Gravity.CENTER);
        page.addView(intro, params(-1, -2, 0, 0, 0, 12));

        TextView explain = text("Chọn ảnh trận đấu để phân tích ngoại tuyến. Bộ dò màu thử nghiệm tìm các vùng vàng giống hoa Flo và đánh dấu vùng nút theo bố cục HUD. Đây chưa phải mô hình AI đã huấn luyện; hiệu ứng vàng có thể tạo nhận diện nhầm.", 14, 0xFFE7DADA, false);
        page.addView(explain, params(-1, -2, 0, 0, 0, 10));

        addButton(page, "CHỌN ẢNH CHỤP MÀN HÌNH", v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("image/*");
            pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(pick, PICK_SCREENSHOT);
        });

        addButton(page, "CHỌN VIDEO MÚA FLO", v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("video/*");
            pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(pick, PICK_VIDEO);
        });
        addButton(page, "PHÂN TÍCH HOA VÀ TỌA ĐỘ NÚT", v -> analyzeSelectedImage());
        addButton(page, "QUÉT VIDEO THEO DÒNG THỜI GIAN", v -> analyzeSelectedVideo());

        screenshotView = new ImageView(this);
        screenshotView.setAdjustViewBounds(true);
        screenshotView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        screenshotView.setBackgroundColor(0xFF302424);
        page.addView(screenshotView, params(-1, dp(230), 0, 8, 0, 6));

        analysisStatus = text("Chưa có ảnh. Độ phân giải màn hình mục tiêu: 2400 × 1080.", 13, 0xFFFFD0A0, false);
        page.addView(analysisStatus, params(-1, -2, 0, 0, 0, 8));
        coordinateResults = text("Kết quả tọa độ sẽ hiển thị tại đây.", 13, 0xFFFFFFFF, false);
        coordinateResults.setBackgroundColor(0xFF302424);
        coordinateResults.setPadding(dp(10), dp(10), dp(10), dp(10));
        page.addView(coordinateResults, params(-1, -2, 0, 0, 0, 14));

        TextView comboTitle = text("SỔ TAY COMBO FLO", 18, 0xFFFF6666, true);
        page.addView(comboTitle, params(-1, -2, 0, 4, 0, 6));
        TextView combo = text(
            "• Dùng chiêu 1 trúng mục tiêu để tạo hoa.\n" +
            "• Di chuyển qua hoa để kích hoạt nội tại và hồi chiêu 2.\n" +
            "• Luyện đánh thường xen kẽ chiêu 2 và nhặt hoa.\n" +
            "• Tùy tình huống mà giữ chiêu cuối để áp sát.\n\n" +
            "Đây là hướng dẫn luyện tập, không phải chuỗi thao tác tự động.", 14, 0xFFE7DADA, false);
        page.addView(combo, params(-1, -2, 0, 0, 0, 14));

        TextView macroTitle = text("MACRO TỌA ĐỘ (TÙY CHỌN)", 17, 0xFFFF6666, true);
        page.addView(macroTitle, params(-1, -2, 0, 4, 0, 6));
        page.addView(text("Mỗi dòng: X,Y,độ_trễ_ms. Tọa độ do bạn tự nhập.", 13, 0xFFE7DADA, false));

        stepsInput = new EditText(this);
        stepsInput.setTextColor(0xFFFFFFFF);
        stepsInput.setHintTextColor(0xFFBBAAAA);
        stepsInput.setHint("900,700,250");
        stepsInput.setGravity(Gravity.TOP | Gravity.START);
        stepsInput.setMinLines(3);
        stepsInput.setText("900,700,250\n1050,820,400\n900,700,350");
        stepsInput.setBackgroundColor(0xFF302424);
        stepsInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        page.addView(stepsInput, params(-1, -2, 0, 8, 0, 8));

        addButton(page, "LƯU CẤU HÌNH MACRO", v -> saveSteps());
        addButton(page, "CẤP QUYỀN HIỂN THỊ NỔI", v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            } else toast("Đã có quyền hiển thị nổi");
        });
        addButton(page, "BẬT DỊCH VỤ TRỢ NĂNG", v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        addButton(page, "MỞ BẢNG NỔI START / STOP", v -> {
            if (!saveSteps()) return;
            if (!Settings.canDrawOverlays(this)) {
                toast("Hãy cấp quyền hiển thị nổi trước");
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                return;
            }
            startService(new Intent(this, FloatingPanelService.class));
        });

        TextView disclaimer = text("Giới hạn: bộ dò hoa hiện dùng xử lý màu ảnh, chưa phải mạng nơ-ron đã huấn luyện và chưa nhận diện ổn định mọi hiệu ứng. Tọa độ nút là điểm tham chiếu theo bố cục HUD. Ứng dụng chỉ phân tích nội dung đang hiển thị, không đọc bộ nhớ game hoặc dữ liệu bị che.", 12, 0xFFFFB8B8, false);
        page.addView(disclaimer, params(-1, -2, 0, 14, 0, 0));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
        String saved = getSharedPreferences("macro", MODE_PRIVATE).getString("steps", null);
        if (saved != null) stepsInput.setText(saved);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_VIDEO && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedVideoUri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(selectedVideoUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                analysisStatus.setText("Đã chọn video mẫu. Nhấn QUÉT VIDEO để theo dõi hoa theo thời gian.");
                coordinateResults.setText("Video đã sẵn sàng để quét.");
                toast("Đã chọn video múa Flo");
            } catch (Exception e) { toast("Không mở được video: " + e.getMessage()); }
        }
        if (requestCode == PICK_SCREENSHOT && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                InputStream in = getContentResolver().openInputStream(uri);
                sourceBitmap = BitmapFactory.decodeStream(in);
                if (in != null) in.close();
                if (sourceBitmap != null) {
                    screenshotView.setImageBitmap(sourceBitmap);
                    analysisStatus.setText("Đã nạp ảnh " + sourceBitmap.getWidth() + " × " + sourceBitmap.getHeight() + ". Nhấn PHÂN TÍCH để dò.");
                    coordinateResults.setText("Ảnh đã sẵn sàng. Chưa chạy phân tích.");
                } else toast("Không đọc được ảnh này");
            } catch (Exception e) {
                toast("Lỗi đọc ảnh: " + e.getMessage());
            }
        }
    }

    private void analyzeSelectedImage() {
        if (sourceBitmap == null) {
            toast("Hãy chọn ảnh trận đấu trước");
            return;
        }
        analysisStatus.setText("Đang phân tích ảnh ngoại tuyến...");
        final Bitmap input = sourceBitmap;
        new Thread(() -> {
            DetectionResult result = detect(input);
            runOnUiThread(() -> {
                screenshotView.setImageBitmap(result.annotated);
                analysisStatus.setText("Hoàn tất • " + result.flowers.size() + " vùng giống hoa • ảnh " + input.getWidth() + " × " + input.getHeight());
                StringBuilder out = new StringBuilder();
                out.append("TỌA ĐỘ QUY ĐỔI THEO MÀN HÌNH 2400 × 1080\n");
                out.append("Ảnh nguồn: ").append(input.getWidth()).append(" × ").append(input.getHeight()).append("\n\n");
                if (result.flowers.isEmpty()) out.append("Chưa tìm thấy vùng màu giống hoa. Thử ảnh có hoa sáng, rõ hơn.\n");
                for (int i = 0; i < result.flowers.size(); i++) {
                    Point p = result.flowers.get(i);
                    out.append("Hoa nghi vấn ").append(i + 1).append(": X=").append(p.x).append(", Y=").append(p.y).append("\n");
                }
                out.append("\nĐIỂM THAM CHIẾU NÚT HUD (ước lượng theo bố cục)\n");
                String[] names = {"Joystick","Biến về","Hồi máu","Bộc phá","Chiêu sát thương","Chiêu miễn khống","Chiêu choáng","Đánh thường"};
                float[][] anchors = {{0.161f,0.781f},{0.474f,0.854f},{0.547f,0.854f},{0.619f,0.854f},{0.763f,0.645f},{0.850f,0.495f},{0.698f,0.844f},{0.870f,0.810f}};
                for (int i=0;i<names.length;i++) {
                    out.append(names[i]).append(": X=").append(Math.round(anchors[i][0]*TARGET_W))
                       .append(", Y=").append(Math.round(anchors[i][1]*TARGET_H)).append("\n");
                }
                out.append("\nLưu ý: hoa là phát hiện màu thử nghiệm; nút là tọa độ HUD ước lượng, chưa tự hiệu chỉnh theo mọi bố cục.");
                coordinateResults.setText(out.toString());
            });
        }).start();
    }


    private void analyzeSelectedVideo() {
        if (selectedVideoUri == null) { toast("Hãy chọn video múa Flo trước"); return; }
        analysisStatus.setText("Đang quét video theo thời gian...");
        final Uri uri = selectedVideoUri;
        new Thread(() -> {
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            StringBuilder report = new StringBuilder();
            int sampled = 0, hits = 0;
            try {
                retriever.setDataSource(this, uri);
                String ds = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                long duration = Long.parseLong(ds == null ? "0" : ds);
                report.append("PHÂN TÍCH VIDEO MÚA FLO\nThời lượng: ").append(duration / 1000f).append(" giây\n");
                report.append("Tọa độ chuẩn hóa theo màn hình 2400 × 1080\n\n");
                Bitmap preview = null;
                for (long ms = 0; ms < duration; ms += 500) {
                    Bitmap frame = retriever.getFrameAtTime(ms * 1000, MediaMetadataRetriever.OPTION_CLOSEST);
                    if (frame == null) continue;
                    DetectionResult dr = detect(frame);
                    sampled++;
                    hits += dr.flowers.size();
                    if (ms == 0 || ms + 500 >= duration) preview = dr.annotated;
                    if (!dr.flowers.isEmpty()) {
                        report.append(String.format(java.util.Locale.US, "%.1fs: ", ms / 1000f));
                        for (int i = 0; i < dr.flowers.size(); i++) {
                            Point p = dr.flowers.get(i);
                            if (i > 0) report.append(" | ");
                            report.append("hoa? X=").append(p.x).append(" Y=").append(p.y);
                        }
                        report.append("\n");
                    }
                    frame.recycle();
                }
                report.append("\nKhung hình lấy mẫu: ").append(sampled);
                report.append("\nLượt phát hiện vùng giống hoa: ").append(hits);
                report.append("\n\nHUD tham chiếu: joystick (386,843), biến về (1138,922), hồi máu (1313,922), bộc phá (1486,922).");
                report.append("\nCác nút kỹ năng bên phải cần hiệu chỉnh theo bố cục HUD thực tế.");
                report.append("\n\nĐây là dò màu vàng trên video, chưa phải AI đã huấn luyện; hiệu ứng vàng có thể gây nhận diện nhầm. Chỉ phân tích hình ảnh, không tự điều khiển game.");
                final Bitmap last = preview;
                final int frameCount = sampled, flowerHits = hits;
                runOnUiThread(() -> {
                    if (last != null) screenshotView.setImageBitmap(last);
                    analysisStatus.setText("Đã quét " + frameCount + " khung hình • " + flowerHits + " lượt nghi vấn hoa.");
                    coordinateResults.setText(report.toString());
                });
            } catch (Exception e) {
                runOnUiThread(() -> { analysisStatus.setText("Không quét được video."); toast("Lỗi: " + e.getMessage()); });
            } finally { try { retriever.release(); } catch (Exception ignored) {} }
        }).start();
    }

    private DetectionResult detect(Bitmap src) {
        final int step = 3;
        int w = Math.max(1, src.getWidth() / step);
        int h = Math.max(1, src.getHeight() / step);
        Bitmap small = Bitmap.createScaledBitmap(src, w, h, true);
        int[] pixels = new int[w*h];
        small.getPixels(pixels, 0, w, 0, 0, w, h);
        boolean[] seen = new boolean[w*h];
        ArrayList<Point> flowers = new ArrayList<>();
        int[] queue = new int[w*h];
        for (int y=4; y<h-4; y++) {
            for (int x=4; x<w-4; x++) {
                int start=y*w+x;
                if (seen[start] || !isFlowerGold(pixels[start])) continue;
                int head=0, tail=0, minX=x, maxX=x, minY=y, maxY=y, sumX=0, sumY=0;
                queue[tail++]=start; seen[start]=true;
                while(head<tail) {
                    int idx=queue[head++], px=idx%w, py=idx/w;
                    minX=Math.min(minX,px); maxX=Math.max(maxX,px);
                    minY=Math.min(minY,py); maxY=Math.max(maxY,py);
                    sumX+=px; sumY+=py;
                    int[] ns={idx-1,idx+1,idx-w,idx+w};
                    for(int ni:ns) {
                        if(ni<0 || ni>=pixels.length || seen[ni]) continue;
                        int nx=ni%w, ny=ni/w;
                        if(Math.abs(nx-px)>1 || Math.abs(ny-py)>1) continue;
                        if(isFlowerGold(pixels[ni])) { seen[ni]=true; queue[tail++]=ni; }
                    }
                }
                int bw=maxX-minX+1, bh=maxY-minY+1;
                if(tail>=5 && tail<=260 && bw>=3 && bh>=3 && bw<=32 && bh<=34 && bw/(float)bh>0.35f && bw/(float)bh<2.4f) {
                    float cx=sumX/(float)tail, cy=sumY/(float)tail;
                    // Ignore the HUD and skill buttons; flowers are expected in the visible playfield.
                    if(cx>w*0.18f && cx<w*0.84f && cy>h*0.12f && cy<h*0.82f) {
                        int originalX=Math.round(cx*step*TARGET_W/(float)src.getWidth());
                        int originalY=Math.round(cy*step*TARGET_H/(float)src.getHeight());
                        flowers.add(new Point(originalX,originalY));
                    }
                }
            }
        }
        Bitmap annotated=src.copy(Bitmap.Config.ARGB_8888,true);
        Canvas canvas=new Canvas(annotated);
        Paint paint=new Paint( Paint.ANTI_ALIAS_FLAG );
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(3f,src.getWidth()/500f)); paint.setColor(Color.GREEN);
        for(Point p:flowers) {
            float x=p.x*src.getWidth()/(float)TARGET_W, y=p.y*src.getHeight()/(float)TARGET_H;
            canvas.drawCircle(x,y,src.getWidth()*0.018f,paint);
        }
        paint.setColor(Color.CYAN); paint.setStrokeWidth(Math.max(2f,src.getWidth()/700f));
        float[][] a={{0.161f,0.781f},{0.474f,0.854f},{0.547f,0.854f},{0.619f,0.854f},{0.763f,0.645f},{0.850f,0.495f},{0.698f,0.844f},{0.870f,0.810f}};
        for(float[] v:a) {
            float x=v[0]*src.getWidth(), y=v[1]*src.getHeight();
            canvas.drawCircle(x,y,src.getWidth()*0.022f,paint);
        }
        return new DetectionResult(annotated,flowers);
    }

    private boolean isFlowerGold(int color) {
        float[] hsv=new float[3];
        Color.colorToHSV(color,hsv);
        return hsv[0]>=28f && hsv[0]<=62f && hsv[1]>=0.48f && hsv[2]>=0.72f;
    }

    private static class Point { final int x,y; Point(int x,int y){this.x=x;this.y=y;} }
    private static class DetectionResult {
        final Bitmap annotated; final ArrayList<Point> flowers;
        DetectionResult(Bitmap b,ArrayList<Point> p){annotated=b;flowers=p;}
    }

    private boolean saveSteps() {
        String value = stepsInput.getText().toString().trim();
        if (!valid(value)) { toast("Sai định dạng. Mỗi dòng X,Y,độ_trễ_ms; độ trễ 50–5000."); return false; }
        getSharedPreferences("macro", MODE_PRIVATE).edit().putString("steps", value).apply();
        toast("Đã lưu " + value.split("\\n").length + " thao tác");
        return true;
    }
    private boolean valid(String value) {
        if (value.isEmpty()) return false;
        String[] lines=value.split("\\n");
        if(lines.length>30)return false;
        for(String line:lines) {
            String[] p=line.trim().split(",");
            if(p.length!=3)return false;
            try { int x=Integer.parseInt(p[0].trim()), y=Integer.parseInt(p[1].trim()), d=Integer.parseInt(p[2].trim());
                if(x<0||x>TARGET_W||y<0||y>TARGET_H||d<50||d>5000)return false;
            } catch(Exception e){return false;}
        }
        return true;
    }
    private TextView text(String value,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,1); return t;
    }
    private LinearLayout.LayoutParams params(int width,int height,int left,int top,int right,int bottom) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width,height);
        p.setMargins(dp(left),dp(top),dp(right),dp(bottom)); return p;
    }
    private void addButton(LinearLayout parent,String label,View.OnClickListener action) {
        Button b=new Button(this); b.setText(label); b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF9D1010));
        parent.addView(b,params(-1,-2,0,4,0,4)); b.setOnClickListener(action);
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
package com.cxygzl.biz.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.cxygzl.biz.vo.CutImgVO;
import lombok.SneakyThrows;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-29 08:42
 */
public class ImgUtil {

    public static CutImgVO cutImg(String path, int num) {
        File file = FileUtil.file(path);

        BufferedImage bufferedImage = cn.hutool.core.img.ImgUtil.read(file);
        //获取图片的宽度高度
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();

        String dest = StrUtil.format("/tmp/{}", IdUtil.fastSimpleUUID());

        cn.hutool.core.img.ImgUtil.slice(file, new File(dest), width / num, height);

        List<String> listed = FileUtil.listFileNames(dest);

        CollUtil.sort(listed, new Comparator<String>() {
            @Override
            public int compare(String o1, String o2) {
                return o1.compareTo(o2);
            }
        });

        List<String> pathList=new ArrayList<>();
        for (String s : listed) {
            pathList.add(StrUtil.format("{}/{}",dest,s));
        }

        CutImgVO cutImgVO=new CutImgVO();
        cutImgVO.setWidth(width/num);
        cutImgVO.setHeight(height);
        cutImgVO.setPathList(pathList);


        return cutImgVO;

    }

    public static String buildTextImg(String text) {
        Font font = new Font("黑体", Font.BOLD, 100);


        FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, true);
        Rectangle rec = font.getStringBounds(text, frc).getBounds();

        String s = pureColorPictures((int) (rec.width * 1.2), rec.height + 20);
        return addSignatureText(s, text, 0, (int) (rec.getHeight() / 2));
    }


    @SneakyThrows
    //生成黑色底图
    public static String pureColorPictures(int width, int height) {
        //width 生成图宽度
        // height 生成图高度
        //创建一个width xheight ，RGB高彩图，类型可自定
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        //取得图形
        Graphics g = img.getGraphics();
        //设置颜色
        g.setColor(Color.white);
        //填充
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        //在d盘创建个文件
        String pathname = StrUtil.format("/tmp/{}.jpg", IdUtil.fastSimpleUUID());
        File file = new File(pathname);

        ImageIO.write(img, "jpg", file);


        return pathname;
    }

    public static String addSignatureText(String path, String word) {
        File file = FileUtil.file(path);

        BufferedImage bufferedImage = cn.hutool.core.img.ImgUtil.read(file);
        //获取图片的宽度高度
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();

        Font font = new Font("黑体", Font.BOLD, 50);


        FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, true);
        Rectangle rec = font.getStringBounds(word, frc).getBounds();


        return addSignatureText(path, word, (int) (width - rec.getWidth()) / 2, (int) (height - rec.getHeight()) / 2);
    }

    public static String addSignatureText(String path, String word, int x, int y) {
        File file = FileUtil.file(path);


        Font font = new Font("黑体", Font.BOLD, 50);


        String targetPath = StrUtil.format("/tmp/{}.{}", IdUtil.fastSimpleUUID(), FileUtil.getSuffix(path));

        cn.hutool.core.img.ImgUtil.pressText(//
                file, //
                FileUtil.file(targetPath), //
                word, Color.BLUE, //文字
                font, //字体
                x, //x坐标修正值。 默认在中间，偏移量相对于中间偏移
                y, //y坐标修正值。 默认在中间，偏移量相对于中间偏移
                1f//透明度：alpha 必须是范围 [0.0, 1.0] 之内（包含边界值）的一个浮点数字
        );
        return targetPath;
    }

}

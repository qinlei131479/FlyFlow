package com.cxygzl.biz.utils;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * @author Huijun Zhao
 * @description
 * @date 2023-11-29 08:42
 */
public class ImgUtil {


    public static String buildTextImg(String text) {
        Font font = new Font("黑体", Font.BOLD, 100);


        FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, true);
        Rectangle rec = font.getStringBounds(text, frc).getBounds();

        String s = pureColorPictures((int) (rec.width + 100), rec.height + 20,text,font, 0, (int) (rec.getHeight()));
//        return addSignatureText(s, text, 0, (int) (rec.getHeight() / 2));
        return s;
    }


    @SneakyThrows
    //生成黑色底图
    public static String pureColorPictures(int width, int height,String text,Font font,int x,int y) {
        //width 生成图宽度
        // height 生成图高度
        //创建一个width xheight ，RGB高彩图，类型可自定
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        //取得图形
        Graphics2D g = img.createGraphics();


// ----------  增加下面的代码使得背景透明  -----------------
        img = g.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        g.dispose();
        g = img.createGraphics();



// 画图
        g.setColor(new Color(218,37,29));
        g.setStroke(new BasicStroke(1));

        g.setFont(font);
        g.drawString(text,x+20,y+10);

//        g.drawLine(0,0,width-1,0);
//        g.drawLine(width-1,0,width-1,height-1);
//        g.drawLine(width-1,height-1,0,height-1);
//        g.drawLine(0,height-1,0,0);
//释放对象
        g.dispose();

        //在d盘创建个文件
        String pathname = StrUtil.format("/tmp/{}.png", IdUtil.fastSimpleUUID());
        File file = new File(pathname);

        ImageIO.write(img, "png", file);


        return pathname;
    }



}

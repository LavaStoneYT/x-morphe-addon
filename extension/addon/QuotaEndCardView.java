package app.morphe.extension.newx.addon;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/** End card: Home = animated checkmark + text + native Who-to-follow; Search = text only. */
public final class QuotaEndCardView extends LinearLayout {
    public QuotaEndCardView(Context context, boolean home, boolean animate, View whoToFollow){
        super(context); setOrientation(VERTICAL);
        int pad=dp(context,24); setPadding(pad,pad,pad,pad);
        if(home){
            CheckmarkView check=new CheckmarkView(context);
            addView(check,new LayoutParams(dp(context,56),dp(context,56)));
            TextView tv=new TextView(context); tv.setText("You\u2019ve reached the end");
            tv.setTextSize(18); tv.setTextColor(Color.parseColor("#0F1419"));
            addView(tv);
            if(whoToFollow!=null) addView(whoToFollow);
            if(animate) check.animateOnce();
        } else {
            TextView tv=new TextView(context); tv.setText("You\u2019ve reached the end");
            tv.setTextSize(16); tv.setTextColor(Color.parseColor("#536471"));
            addView(tv);
        }
    }
    private static int dp(Context c,int v){return (int)(v*c.getResources().getDisplayMetrics().density);}
    static final class CheckmarkView extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path full=new Path(); private final Path draw=new Path(); private final PathMeasure measure=new PathMeasure();
        private float fraction=1f;
        CheckmarkView(Context c){super(c); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(c,5)); paint.setStrokeCap(Paint.Cap.ROUND); paint.setColor(Color.parseColor("#1D9BF0"));
            float w=dp(c,56); full.moveTo(w*0.2f,w*0.55f); full.lineTo(w*0.42f,w*0.75f); full.lineTo(w*0.8f,w*0.3f); measure.setPath(full,false);}
        void animateOnce(){ fraction=0f; ValueAnimator a=ValueAnimator.ofFloat(0f,1f); a.setDuration(600); a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(an->{fraction=(float)an.getAnimatedValue(); invalidate();}); a.start(); }
        @Override protected void onDraw(Canvas canvas){ draw.reset(); measure.getSegment(0,measure.getLength()*fraction,draw,true); canvas.drawPath(draw,paint); }
    }
}

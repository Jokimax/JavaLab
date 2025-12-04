package org.jokimax.mortgageapp.UI;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.jokimax.mortgageapp.R;
import org.jokimax.mortgageapp.model.Payment;

import java.util.List;

/**
 * RecyclerView adapteris mokėjimų sąrašo rodymui.
 */
public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {
    private List<Payment> payments;

    /**
     * Sukuria adapterį su pradiniu mokėjimų sąrašu.
     * @param payments mokėjimų sąrašas
     */
    public PaymentAdapter(List<Payment> payments) {
        this.payments = payments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Payment p = payments.get(position);
        holder.tvDate.setText(p.getDate().toString());
        holder.tvInterest.setText(p.getInterestAmount().toPlainString());
        holder.tvPrincipal.setText(p.getPrincipalAmount().toPlainString());
        holder.tvTotal.setText(p.getInterestAmount().add(p.getPrincipalAmount()).toPlainString());
        holder.tvLeft.setText(p.getUnpaidAmountLeft().toPlainString());
        holder.tvType.setText(p.getType() == null ? "" : p.getType().toString());
    }

    @Override
    public int getItemCount() { return payments.size(); }

    /**
     * Atnaujina mokėjimų sąrašą ir praneša RecyclerView apie pokyčius.
     * @param newPayments naujas mokėjimų sąrašas
     */
    public void updateList(List<Payment> newPayments) {
        this.payments = newPayments;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder klasė saugo UI elementus vienam mokėjimui.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvInterest, tvPrincipal, tvTotal, tvLeft, tvType;
        public ViewHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvDate);
            tvInterest = v.findViewById(R.id.tvInterest);
            tvPrincipal = v.findViewById(R.id.tvPrincipal);
            tvTotal = v.findViewById(R.id.tvTotal);
            tvLeft = v.findViewById(R.id.tvLeft);
            tvType = v.findViewById(R.id.tvType);
        }
    }
}
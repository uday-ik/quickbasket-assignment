# QuickBasket: how ordering works (business rules)

*Owner: Marco Bellini, Product (Growth). Last updated: March 2026, for the spring campaign.*

Hi! This is the page I point people to when they ask "wait, why did the app do that?". It's meant
for ops, support and anyone new on the engineering side. If something here doesn't match what you
see, ping me on Slack. (Engineering: please keep this up to date when you change things!)

---

## 1. Delivery

- We deliver in **one-hour slots**. You pick a slot at checkout.
- You can book a slot until **90 minutes before it starts**. After that it disappears from the app.
- Slots have limited capacity (riders are finite!). A full slot can't be booked.
- **Orders over $35 ship free!** Otherwise delivery is a flat **$4.99**.

## 2. Promo codes

- Marketing runs three kinds of promos:
  - **% off** the whole basket (e.g. `FRESH15` = 15% off),
  - **$ off** above a minimum spend (e.g. `SAVE5` = $5 off when you spend $30 or more),
  - **buy X get Y free** on one product (e.g. `BOGO-AVOCADO` = buy one avocado, get one free).
- For the spring campaign we made codes stackable: **customers can combine up to two promo codes
  at checkout**, and both discounts apply.
- Codes that are expired or mistyped are just ignored (no error, the order still goes through).

## 3. Stock & holding items

- When you check out, we **hold your items for 15 minutes** while you pay, so nobody else can buy
  them out from under you.
- If you don't pay in time, the hold is released and the order is cancelled automatically.
- Once you've paid, the items are yours.

## 4. Payment

- If our card processor has a hiccup, we retry automatically. **You will never be charged twice**
  for the same order, even if we retry.
- A declined card doesn't cancel the order: you can try another card while the hold lasts.

## 5. Fraud checks

- **New accounts (less than a week old) placing a big order (over $150)** get a quick manual check
  by the ops team before we confirm the order. This has cut our chargebacks a lot.
- Ops approves the order from the admin tools and it carries on as normal.

## 6. Loyalty points

- You earn **1 point per dollar** you spend on groceries. Delivery fees don't earn points.
- Points land in your account **when your order is confirmed**.
- If an order is cancelled, the points it earned are taken back.

## 7. Cancellations & refunds

- You can cancel **any time before we start packing** your order.
- **Cancel before packing → full refund, delivery fee included.** No questions asked.
- Once the order is packed, it can't be cancelled in the app. Customers need to contact support.

## 8. Order statuses (what customers see)

| Status | What it means |
|---|---|
| Pending payment | Checked out, waiting for payment (items held for 15 min) |
| Under review | Paid, waiting for our quick fraud check |
| Confirmed | Paid and accepted, waiting to be packed |
| Packed | Bagged and ready for a rider |
| Out for delivery | On its way! |
| Delivered | Enjoy! |
| Cancelled | Cancelled by you, or not paid in time |

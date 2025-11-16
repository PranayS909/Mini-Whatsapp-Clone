# Supabase Setup Guide

This application now uses Supabase as the cloud database backend instead of MySQL. This makes it much easier to use across devices without network configuration or firewall setup!

## Why Supabase?

- ✅ **No MySQL installation required** - It's a cloud service
- ✅ **Works instantly across devices** - No network configuration needed
- ✅ **Free tier available** - Perfect for prototyping
- ✅ **Automatic backups** - Your data is safe
- ✅ **Simple API** - RESTful API is easy to use

## Quick Start

### Step 1: Create Supabase Project

1. Go to https://supabase.com/
2. Sign up or log in
3. Click "New Project"
4. Fill in project details:
   - **Name**: encrypted-messaging (or any name)
   - **Database Password**: Choose a strong password (save it!)
   - **Region**: Choose closest to you
5. Click "Create new project"
6. Wait 1-2 minutes for project to be created

### Step 2: Get API Credentials

1. In your Supabase project dashboard, go to **Settings** → **API**
2. Copy these values:
   - **Project URL**: `https://xxxxx.supabase.co`
   - **anon public key**: Long string starting with `eyJ...`
   - **service_role key**: Long string (optional, for admin access)

### Step 3: Create Database Tables

1. In Supabase dashboard, go to **SQL Editor**
2. Click **New Query**
3. Copy and paste the contents of `sql/supabase_schema.sql`
4. Click **Run** (or press F5)
5. You should see "Success. No rows returned"

### Step 4: Run the Application

**Option A: Using Command Line**

```bash
# Windows
run.bat person1 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

# Linux/Mac
./run.sh person1 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

Replace:
- `https://xxxxx.supabase.co` with your Project URL
- `eyJ...` with your anon public key

**Option B: Using Dialogs (Easier)**

Just run without arguments:
```bash
# Windows
run.bat

# Linux/Mac
./run.sh
```

The app will show dialogs to:
1. Select user (person1 or person2)
2. Enter Supabase URL
3. Enter API key

### Step 5: Run on Second Device

On the second device:
1. Use the same Supabase URL and API key
2. Run as `person2`:
   ```bash
   run.bat person2 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ```

Both devices will now connect to the same Supabase database!

## Project Structure in Supabase

After running the schema, you'll have these tables:

- **server_table**: Stores server's RSA public key
- **person1_table**: Stores Person 1's keys and messages
- **person2_table**: Stores Person 2's keys and messages

You can view and manage these tables in Supabase dashboard under **Table Editor**.

## Security Notes

### For Development/Testing:

- Using the **anon public key** is fine for testing
- The app will work with anon key if RLS policies are not enabled
- All data is still encrypted (AES encryption)

### For Production:

1. **Enable Row Level Security (RLS)** on tables
2. **Create proper RLS policies** based on user authentication
3. **Use service_role key** only on backend servers (never in client apps)
4. **Implement Supabase Auth** for user authentication
5. **Rotate API keys** regularly

## Troubleshooting

### "Supabase connection failed"

1. **Check your internet connection**
2. **Verify Supabase URL** - Should be `https://xxxxx.supabase.co`
3. **Verify API key** - Copy the full anon key from Settings → API
4. **Check Supabase project status** - Make sure project is not paused
5. **Verify tables exist** - Run the schema SQL again if needed

### "Table doesn't exist" errors

1. Go to Supabase SQL Editor
2. Run the `sql/supabase_schema.sql` script again
3. Check Table Editor to verify tables were created

### Messages not syncing

1. **Verify both devices use the same Supabase URL and key**
2. **Check Supabase dashboard** - Look in Table Editor to see if messages are being stored
3. **Check console/terminal** - Look for error messages

### Rate Limiting

Supabase free tier has rate limits:
- **500 requests per minute** per project
- **5 GB database size**
- **2 GB bandwidth per month**

If you hit limits:
- Upgrade to Pro plan, or
- Implement message batching/caching to reduce API calls

## Viewing Data in Supabase

1. Go to your Supabase project dashboard
2. Click **Table Editor**
3. Select a table (e.g., `person1_table`)
4. You'll see all rows with encrypted data

**Note**: Messages are stored encrypted, so you'll see base64 strings, not plain text.

## API Usage

The app uses Supabase's REST API (PostgREST) to:
- **SELECT**: Query data from tables
- **INSERT**: Add new messages/keys
- **UPDATE**: Update shared keys during handshake

All operations go through `https://xxxxx.supabase.co/rest/v1/table_name`

## Free Tier Limits

Supabase free tier includes:
- ✅ Unlimited projects
- ✅ 500 MB database space
- ✅ 2 GB bandwidth/month
- ✅ 500 requests/minute

This is more than enough for testing and small-scale use!

## Next Steps

1. **Set up Supabase project** (5 minutes)
2. **Run the schema SQL** (1 minute)
3. **Run the app on both devices** (2 minutes)
4. **Start messaging!** 🎉

No network configuration, no firewall setup, no MySQL installation - it just works!


import java.io.IOException;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import java.util.Iterator;



public class Meteo {
    public static class TokenizerMapper extends Mapper<Object, Text, IntWritable, IntWritable>{
        public void map(Object key, Text value, Context context) throws IOException, InterruptedException {
            String tokens[] = value.toString().split(" : ");
            context.write(new IntWritable(Integer.parseInt(tokens[2])), new IntWritable(Integer.parseInt(tokens[3])));
        }
    }

    public static class IntSumReducer extends Reducer<IntWritable,IntWritable,IntWritable,IntWritable> {
        public void reduce(IntWritable year, Iterable<IntWritable> temperatures, Context context) throws IOException, InterruptedException {
            Iterator<IntWritable> it = temperatures.iterator();
            int max = it.next().get();
            for (IntWritable temperature : temperatures) {
                int temperature_int = temperature.get();
                if (temperature_int > max) {
                    max = temperature_int;
                }
            }
            context.write(year, new IntWritable(max));
        }
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        Job job = Job.getInstance(conf, "word count");
        job.setJarByClass(Meteo.class);
        job.setMapperClass(TokenizerMapper.class);
        job.setCombinerClass(IntSumReducer.class);
        job.setReducerClass(IntSumReducer.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));
        long t1 = System.currentTimeMillis();
        int res = job.waitForCompletion(true) ? 0 : 1;
        long t2 = System.currentTimeMillis();
        System.out.println("time in ms ="+(t2-t1));
        System.exit(res);
    }
}